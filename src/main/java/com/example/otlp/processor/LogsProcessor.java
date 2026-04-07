package com.example.otlp.processor;

import com.example.otlp.hook.TurnBuffer;
import com.example.otlp.model.*;
import io.opentelemetry.proto.collector.logs.v1.ExportLogsServiceRequest;
import io.opentelemetry.proto.common.v1.AnyValue;
import io.opentelemetry.proto.common.v1.KeyValue;
import io.opentelemetry.proto.logs.v1.LogRecord;
import io.opentelemetry.proto.resource.v1.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class LogsProcessor {

    private static final Logger log = LoggerFactory.getLogger(LogsProcessor.class);

    private final TurnBuffer turnBuffer;

    public LogsProcessor(TurnBuffer turnBuffer) {
        this.turnBuffer = turnBuffer;
    }

    public void process(ExportLogsServiceRequest request) {
        request.getResourceLogsList().forEach(resourceLogs -> {
            String sessionId = extractSessionId(resourceLogs.getResource());
            resourceLogs.getScopeLogsList().forEach(scopeLogs ->
                    scopeLogs.getLogRecordsList().forEach(record ->
                            processLogRecord(sessionId, record)));
        });
    }

    private void processLogRecord(String sessionId, LogRecord record) {
        Map<String, AnyValue> attrs = buildAttrMap(record.getAttributesList());
        String eventName = getStringAttr(attrs, "event.name");

        if (!eventName.startsWith("claude_code.")) {
            return;
        }

        long nanos = record.getTimeUnixNano();
        Instant ts = Instant.ofEpochSecond(nanos / 1_000_000_000L, nanos % 1_000_000_000L);

        switch (eventName) {
            case "claude_code.user_prompt"  -> printPromptEvent(sessionId, attrs, ts);
            case "claude_code.api_request"  -> printApiRequestEvent(sessionId, attrs, ts);
            case "claude_code.tool_result"  -> printToolResultEvent(sessionId, attrs, ts);
            case "claude_code.api_error"    -> printApiErrorEvent(sessionId, attrs, ts);
            case "claude_code.tool_decision" -> printToolDecisionEvent(sessionId, attrs, ts);
            default -> log.warn("[UNKNOWN_EVENT] name={} session={}", eventName, sessionId);
        }
    }

    private void printPromptEvent(String sessionId, Map<String, AnyValue> attrs, Instant ts) {
        var event = new PromptEvent(
                sessionId,
                getLongAttr(attrs, "prompt_length"),
                getStringAttr(attrs, "prompt"),
                ts
        );
        log.info("[USER_PROMPT] session={} promptLength={} prompt={} timestamp={}",
                event.sessionId(), event.promptLength(), event.prompt(), event.timestamp());
        turnBuffer.startFromOtlp(event);
    }

    private void printApiRequestEvent(String sessionId, Map<String, AnyValue> attrs, Instant ts) {
        var event = new ApiRequestEvent(
                sessionId,
                getStringAttr(attrs, "model"),
                getDoubleAttr(attrs, "cost_usd"),
                getLongAttr(attrs, "input_tokens"),
                getLongAttr(attrs, "output_tokens"),
                getLongAttr(attrs, "duration_ms"),
                ts
        );
        log.info("[API_REQUEST] session={} model={} cost=${} in={} out={} dur={}ms ts={}",
                event.sessionId(), event.model(), String.format("%.6f", event.costUsd()),
                event.inputTokens(), event.outputTokens(), event.durationMs(), event.timestamp());
        turnBuffer.addOtlpStep(sessionId, event);
    }

    private void printToolResultEvent(String sessionId, Map<String, AnyValue> attrs, Instant ts) {
        var event = new ToolResultEvent(
                sessionId,
                getStringAttr(attrs, "tool_name"),
                getBoolAttr(attrs, "success"),
                getLongAttr(attrs, "duration_ms"),
                getStringAttr(attrs, "decision_type"),
                ts
        );
        log.info("[TOOL_RESULT] session={} tool={} success={} decision={} dur={}ms ts={}",
                event.sessionId(), event.toolName(), event.success(),
                event.decisionType(), event.durationMs(), event.timestamp());
        turnBuffer.addOtlpStep(sessionId, event);
    }

    private void printApiErrorEvent(String sessionId, Map<String, AnyValue> attrs, Instant ts) {
        var event = new ApiErrorEvent(
                sessionId,
                getStringAttr(attrs, "model"),
                getStringAttr(attrs, "error"),
                (int) getLongAttr(attrs, "status_code"),
                (int) getLongAttr(attrs, "attempt"),
                ts
        );
        log.warn("[API_ERROR] session={} model={} status={} attempt={} error={} ts={}",
                event.sessionId(), event.model(), event.statusCode(),
                event.attempt(), event.error(), event.timestamp());
        turnBuffer.addOtlpStep(sessionId, event);
    }

    private void printToolDecisionEvent(String sessionId, Map<String, AnyValue> attrs, Instant ts) {
        var event = new ToolDecisionEvent(
                sessionId,
                getStringAttr(attrs, "tool_name"),
                getStringAttr(attrs, "decision"),
                getStringAttr(attrs, "source"),
                ts
        );
        log.info("[TOOL_DECISION] session={} tool={} decision={} source={} ts={}",
                event.sessionId(), event.toolName(), event.decision(),
                event.source(), event.timestamp());
        turnBuffer.addOtlpStep(sessionId, event);
    }

    // --- 헬퍼 메서드 ---

    private String extractSessionId(Resource resource) {
        return resource.getAttributesList().stream()
                .filter(kv -> "session.id".equals(kv.getKey()) || "service.instance.id".equals(kv.getKey()))
                .findFirst()
                .map(kv -> kv.getValue().getStringValue())
                .orElse("unknown");
    }

    private Map<String, AnyValue> buildAttrMap(List<KeyValue> kvList) {
        return kvList.stream()
                .collect(Collectors.toMap(KeyValue::getKey, KeyValue::getValue, (a, b) -> a));
    }

    private String getStringAttr(Map<String, AnyValue> attrs, String key) {
        AnyValue v = attrs.get(key);
        return v != null ? v.getStringValue() : "";
    }

    private long getLongAttr(Map<String, AnyValue> attrs, String key) {
        AnyValue v = attrs.get(key);
        if (v == null) return 0L;
        return switch (v.getValueCase()) {
            case INT_VALUE    -> v.getIntValue();
            case DOUBLE_VALUE -> (long) v.getDoubleValue();
            case STRING_VALUE -> {
                try { yield Long.parseLong(v.getStringValue()); }
                catch (NumberFormatException e) { yield 0L; }
            }
            default -> 0L;
        };
    }

    private double getDoubleAttr(Map<String, AnyValue> attrs, String key) {
        AnyValue v = attrs.get(key);
        if (v == null) return 0.0;
        return switch (v.getValueCase()) {
            case DOUBLE_VALUE -> v.getDoubleValue();
            case INT_VALUE    -> (double) v.getIntValue();
            case STRING_VALUE -> {
                try { yield Double.parseDouble(v.getStringValue()); }
                catch (NumberFormatException e) { yield 0.0; }
            }
            default -> 0.0;
        };
    }

    private boolean getBoolAttr(Map<String, AnyValue> attrs, String key) {
        AnyValue v = attrs.get(key);
        if (v == null) return false;
        return switch (v.getValueCase()) {
            case BOOL_VALUE   -> v.getBoolValue();
            case STRING_VALUE -> Boolean.parseBoolean(v.getStringValue());
            default -> false;
        };
    }
}
