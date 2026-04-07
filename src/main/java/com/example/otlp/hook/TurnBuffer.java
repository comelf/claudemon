package com.example.otlp.hook;

import com.example.otlp.hook.model.*;
import com.example.otlp.model.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class TurnBuffer {

    private static final Logger log = LoggerFactory.getLogger(TurnBuffer.class);

    private final Map<String, MutableTurn> ongoing = new ConcurrentHashMap<>();

    /** Hook UserPromptSubmit 수신 시 — 이미 OTLP가 먼저 시작했으면 무시 */
    public void start(UserPromptSubmitEvent e) {
        ongoing.putIfAbsent(e.getSessionId(), new MutableTurn(e.getSessionId(), e));
    }

    /** OTLP PromptEvent 수신 시 — 이미 Hook이 먼저 시작했으면 무시 */
    public void startFromOtlp(PromptEvent e) {
        ongoing.putIfAbsent(e.sessionId(), new MutableTurn(e.sessionId(), e));
    }

    public void addStep(HookEvent e) {
        MutableTurn turn = ongoing.get(e.getSessionId());
        if (turn != null) turn.steps.add(e);
    }

    public void addOtlpStep(String sessionId, Object event) {
        MutableTurn turn = ongoing.get(sessionId);
        if (turn != null) turn.steps.add(event);
    }

    public void finish(HookEvent termination) {
        MutableTurn turn = ongoing.remove(termination.getSessionId());
        if (turn == null) return;
        logTurn(turn.build(termination));
    }

    private void logTurn(TurnRecord r) {
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("[TURN] session=%s duration=%dms promptLen=%d steps=%d result=%s%n",
                r.sessionId(),
                r.durationMs(),
                promptLen(r.prompt()),
                r.steps().size(),
                describeTermination(r.termination())));

        for (int i = 0; i < r.steps().size(); i++) {
            boolean last = (i == r.steps().size() - 1);
            sb.append(String.format("  %s %-22s %s%n",
                    last ? "└─" : "├─",
                    eventLabel(r.steps().get(i)),
                    eventDetail(r.steps().get(i))));
        }

        sb.append(String.format("  └─ %-22s %s",
                eventLabel(r.termination()),
                eventDetail(r.termination())));

        log.info("{}", sb);
    }

    private int promptLen(Object prompt) {
        return switch (prompt) {
            case UserPromptSubmitEvent e -> e.getPrompt().length();
            case PromptEvent e           -> (int) e.promptLength();
            default                      -> 0;
        };
    }

    private String describeTermination(HookEvent e) {
        return switch (e) {
            case StopEvent s        -> "stop(" + s.getReason() + ")";
            case StopFailureEvent s -> "failure(" + s.getError() + ")";
            default                 -> e.getHookEventName();
        };
    }

    private String eventLabel(Object e) {
        return e.getClass().getSimpleName().replace("Event", "");
    }

    private String eventDetail(Object e) {
        return switch (e) {
            // Hook events
            case PreToolUseEvent ev         -> "tool=" + ev.getToolName();
            case PostToolUseEvent ev        -> "tool=" + ev.getToolName() + " success=" + ev.isSuccess();
            case PostToolUseFailureEvent ev -> "tool=" + ev.getToolName() + " error=" + ev.getError();
            case PermissionRequestEvent ev  -> "tool=" + ev.getToolName() + " permission=" + ev.getPermission();
            case PermissionDeniedEvent ev   -> "tool=" + ev.getToolName() + " reason=" + ev.getReason();
            case SubagentStartEvent ev      -> "id=" + ev.getSubagentId() + " task=" + ev.getTask();
            case SubagentStopEvent ev       -> "id=" + ev.getSubagentId() + " success=" + ev.isSuccess();
            case PreCompactEvent ev         -> "contextTokens=" + ev.getContextTokens();
            case PostCompactEvent ev        -> "before=" + ev.getTokensBefore() + " after=" + ev.getTokensAfter();
            case StopEvent ev               -> "reason=" + ev.getReason() + " exitCode=" + ev.getExitCode();
            case StopFailureEvent ev        -> "error=" + ev.getError() + " exitCode=" + ev.getExitCode();
            // OTLP events
            case ApiRequestEvent ev         -> String.format("model=%s cost=$%.6f in=%d out=%d dur=%dms",
                    ev.model(), ev.costUsd(), ev.inputTokens(), ev.outputTokens(), ev.durationMs());
            case ToolResultEvent ev         -> "tool=" + ev.toolName() + " success=" + ev.success() + " dur=" + ev.durationMs() + "ms";
            case ApiErrorEvent ev           -> "model=" + ev.model() + " status=" + ev.statusCode() + " error=" + ev.error();
            case ToolDecisionEvent ev       -> "tool=" + ev.toolName() + " decision=" + ev.decision() + " src=" + ev.source();
            default                         -> "";
        };
    }

    // --- inner ---

    private static class MutableTurn {
        final String sessionId;
        final Object prompt;
        final List<Object> steps = new ArrayList<>();
        final Instant startedAt = Instant.now();

        MutableTurn(String sessionId, Object prompt) {
            this.sessionId = sessionId;
            this.prompt    = prompt;
        }

        TurnRecord build(HookEvent termination) {
            return new TurnRecord(
                    sessionId, prompt, List.copyOf(steps),
                    termination, startedAt, Instant.now());
        }
    }
}
