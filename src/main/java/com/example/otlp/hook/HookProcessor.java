package com.example.otlp.hook;

import com.example.otlp.hook.model.*;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

@Service
public class HookProcessor {

    private static final Logger log = LoggerFactory.getLogger(HookProcessor.class);
    private static final ObjectMapper objectMapper = new ObjectMapper();

    private final TurnBuffer turnBuffer;

    public HookProcessor(TurnBuffer turnBuffer) {
        this.turnBuffer = turnBuffer;
    }

    public void process(HookEvent event) {
        switch (event) {
            case PreToolUseEvent e         -> logPreToolUse(e);
            case PostToolUseEvent e        -> logPostToolUse(e);
            case PostToolUseFailureEvent e -> logPostToolUseFailure(e);
            case PermissionRequestEvent e  -> logPermissionRequest(e);
            case PermissionDeniedEvent e   -> logPermissionDenied(e);
            case UserPromptSubmitEvent e   -> logUserPromptSubmit(e);
            case SessionStartEvent e       -> logSessionStart(e);
            case SessionEndEvent e         -> logSessionEnd(e);
            case StopEvent e               -> logStop(e);
            case StopFailureEvent e        -> logStopFailure(e);
            case SubagentStartEvent e      -> logSubagentStart(e);
            case SubagentStopEvent e       -> logSubagentStop(e);
            case PreCompactEvent e         -> logPreCompact(e);
            case PostCompactEvent e        -> logPostCompact(e);
            case ElicitationEvent e        -> logElicitation(e);
            case ElicitationResultEvent e  -> logElicitationResult(e);
            case InstructionsLoadedEvent e -> logInstructionsLoaded(e);
            case NotificationEvent e       -> logNotification(e);
            case SetupEvent e              -> logSetup(e);
            case TeammateIdleEvent e       -> logTeammateIdle(e);
            case TaskCreatedEvent e        -> logTaskCreated(e);
            case TaskCompletedEvent e      -> logTaskCompleted(e);
            case ConfigChangeEvent e       -> logConfigChange(e);
            case WorktreeCreateEvent e     -> logWorktreeCreate(e);
            case WorktreeRemoveEvent e     -> logWorktreeRemove(e);
            case CwdChangedEvent e         -> logCwdChanged(e);
            case FileChangedEvent e        -> logFileChanged(e);
            default -> log.info("[HOOK/{}] session={}", event.getHookEventName(), event.getSessionId());
        }
    }

    private void logPreToolUse(PreToolUseEvent e) {
        turnBuffer.addStep(e);
        log.info("[HOOK/PreToolUse] session={} tool={}",
                e.getSessionId(), e.getToolName());
    }

    private void logPostToolUse(PostToolUseEvent e) {
        turnBuffer.addStep(e);
        log.info("[HOOK/PostToolUse] session={} tool={} success={}",
                e.getSessionId(), e.getToolName(), e.isSuccess());
    }

    private void logPostToolUseFailure(PostToolUseFailureEvent e) {
        turnBuffer.addStep(e);
        log.warn("[HOOK/PostToolUseFailure] session={} tool={} error={}",
                e.getSessionId(), e.getToolName(), e.getError());
    }

    private void logUserPromptSubmit(UserPromptSubmitEvent e) {
        turnBuffer.start(e);
        log.info("[HOOK/UserPromptSubmit] session={} promptLength={} prompt={}",
                e.getSessionId(), e.getPrompt().length(), e.getPrompt());
    }

    private void logStop(StopEvent e) {
        log.info("[HOOK/Stop] session={} reason={} exitCode={}",
                e.getSessionId(), e.getReason(), e.getExitCode());
        turnBuffer.finish(e);
    }

    private void logSubagentStart(SubagentStartEvent e) {
        turnBuffer.addStep(e);
        log.info("[HOOK/SubagentStart] session={} subagentId={} task={}",
                e.getSessionId(), e.getSubagentId(), e.getTask());
    }

    private void logSubagentStop(SubagentStopEvent e) {
        turnBuffer.addStep(e);
        log.info("[HOOK/SubagentStop] session={} subagentId={} success={}",
                e.getSessionId(), e.getSubagentId(), e.isSuccess());
    }

    private void logPreCompact(PreCompactEvent e) {
        turnBuffer.addStep(e);
        log.info("[HOOK/PreCompact] session={} contextTokens={}",
                e.getSessionId(), e.getContextTokens());
    }

    private void logPostCompact(PostCompactEvent e) {
        turnBuffer.addStep(e);
        log.info("[HOOK/PostCompact] session={} tokensBefore={} tokensAfter={}",
                e.getSessionId(), e.getTokensBefore(), e.getTokensAfter());
    }

    private void logPermissionRequest(PermissionRequestEvent e) {
        turnBuffer.addStep(e);
        log.warn("[HOOK/PermissionRequest] session={} tool={} permission={}",
                e.getSessionId(), e.getToolName(), e.getPermission());
    }

    private void logElicitation(ElicitationEvent e) {
        log.info("[HOOK/Elicitation] session={} message={}",
                e.getSessionId(), e.getMessage());
    }

    private void logElicitationResult(ElicitationResultEvent e) {
        log.info("[HOOK/ElicitationResult] session={} result={}",
                e.getSessionId(), e.getResult());
    }

    private void logInstructionsLoaded(InstructionsLoadedEvent e) {
        log.info("[HOOK/InstructionsLoaded] session={} instructionsLength={}",
                e.getSessionId(), e.getInstructions().length());
    }

    public void processUnknown(String eventType, Object payload) {
        log.info("[HOOK/{}] payload={}", eventType, toJson(payload));
    }

    private void logPermissionDenied(PermissionDeniedEvent e) {
        turnBuffer.addStep(e);
        log.warn("[HOOK/PermissionDenied] session={} tool={} reason={}",
                e.getSessionId(), e.getToolName(), e.getReason());
    }

    private void logSessionStart(SessionStartEvent e) {
        log.info("[HOOK/SessionStart] session={} source={}",
                e.getSessionId(), e.getSource());
    }

    private void logSessionEnd(SessionEndEvent e) {
        log.info("[HOOK/SessionEnd] session={} reason={}",
                e.getSessionId(), e.getReason());
    }

    private void logStopFailure(StopFailureEvent e) {
        log.warn("[HOOK/StopFailure] session={} error={} exitCode={}",
                e.getSessionId(), e.getError(), e.getExitCode());
        turnBuffer.finish(e);
    }

    private void logNotification(NotificationEvent e) {
        log.info("[HOOK/Notification] session={} type={} message={}",
                e.getSessionId(), e.getNotificationType(), e.getMessage());
    }

    private void logSetup(SetupEvent e) {
        log.info("[HOOK/Setup] session={} cwd={}", e.getSessionId(), e.getCwd());
    }

    private void logTeammateIdle(TeammateIdleEvent e) {
        log.info("[HOOK/TeammateIdle] session={} teammateId={}",
                e.getSessionId(), e.getTeammateId());
    }

    private void logTaskCreated(TaskCreatedEvent e) {
        log.info("[HOOK/TaskCreated] session={} taskId={} description={}",
                e.getSessionId(), e.getTaskId(), e.getDescription());
    }

    private void logTaskCompleted(TaskCompletedEvent e) {
        log.info("[HOOK/TaskCompleted] session={} taskId={} success={} result={}",
                e.getSessionId(), e.getTaskId(), e.isSuccess(), e.getResult());
    }

    private void logConfigChange(ConfigChangeEvent e) {
        log.info("[HOOK/ConfigChange] session={} source={} changeType={}",
                e.getSessionId(), e.getConfigSource(), e.getChangeType());
    }

    private void logWorktreeCreate(WorktreeCreateEvent e) {
        log.info("[HOOK/WorktreeCreate] session={} path={} branch={}",
                e.getSessionId(), e.getWorktreePath(), e.getBranch());
    }

    private void logWorktreeRemove(WorktreeRemoveEvent e) {
        log.info("[HOOK/WorktreeRemove] session={} path={}",
                e.getSessionId(), e.getWorktreePath());
    }

    private void logCwdChanged(CwdChangedEvent e) {
        log.info("[HOOK/CwdChanged] session={} {} -> {}",
                e.getSessionId(), e.getOldCwd(), e.getNewCwd());
    }

    private void logFileChanged(FileChangedEvent e) {
        log.info("[HOOK/FileChanged] session={} file={} changeType={}",
                e.getSessionId(), e.getFilePath(), e.getChangeType());
    }

    private String toJson(Object obj) {
        if (obj == null) return "{}";
        try {
            return objectMapper.writeValueAsString(obj);
        } catch (JsonProcessingException ex) {
            return obj.toString();
        }
    }
}
