package com.example.otlp.hook.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public class PostToolUseFailureEvent extends HookEvent {

    private final String toolName;
    private final String error;

    @JsonCreator
    public PostToolUseFailureEvent(
            @JsonProperty("session_id")      String sessionId,
            @JsonProperty("transcript_path") String transcriptPath,
            @JsonProperty("cwd")             String cwd,
            @JsonProperty("permission_mode") String permissionMode,
            @JsonProperty("hook_event_name") String hookEventName,
            @JsonProperty("tool_name")       String toolName,
            @JsonProperty("error_message")   String error) {
        super(sessionId, transcriptPath, cwd, permissionMode, hookEventName);
        this.toolName = toolName != null ? toolName : "";
        this.error    = error    != null ? error    : "";
    }

    public String getToolName() { return toolName; }
    public String getError()    { return error; }
}
