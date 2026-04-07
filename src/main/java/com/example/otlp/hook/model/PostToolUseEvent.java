package com.example.otlp.hook.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.util.Map;

public class PostToolUseEvent extends HookEvent {

    private final String toolName;
    private final Object toolInput;
    private final Object toolResponse;
    private final String toolUseId;

    @JsonCreator
    public PostToolUseEvent(
            @JsonProperty("session_id")      String sessionId,
            @JsonProperty("transcript_path") String transcriptPath,
            @JsonProperty("cwd")             String cwd,
            @JsonProperty("permission_mode") String permissionMode,
            @JsonProperty("hook_event_name") String hookEventName,
            @JsonProperty("tool_name")       String toolName,
            @JsonProperty("tool_input")      Object toolInput,
            @JsonProperty("tool_response")   Object toolResponse,
            @JsonProperty("tool_use_id")     String toolUseId) {
        super(sessionId, transcriptPath, cwd, permissionMode, hookEventName);
        this.toolName     = toolName     != null ? toolName     : "";
        this.toolInput    = toolInput    != null ? toolInput    : Map.of();
        this.toolResponse = toolResponse != null ? toolResponse : Map.of();
        this.toolUseId    = toolUseId    != null ? toolUseId    : "";
    }

    public String getToolName()     { return toolName; }
    public Object getToolInput()    { return toolInput; }
    public Object getToolResponse() { return toolResponse; }
    public String getToolUseId()    { return toolUseId; }

    /** tool_response.success 에서 추출. 없으면 PostToolUse 발생 자체가 성공 의미이므로 true */
    public boolean isSuccess() {
        if (toolResponse instanceof Map<?, ?> map) {
            Object s = map.get("success");
            if (s instanceof Boolean b) return b;
        }
        return true;
    }
}
