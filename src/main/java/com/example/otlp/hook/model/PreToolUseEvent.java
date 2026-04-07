package com.example.otlp.hook.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public class PreToolUseEvent extends HookEvent {

    private final String toolName;
    private final Object toolInput;

    @JsonCreator
    public PreToolUseEvent(
            @JsonProperty("session_id")      String sessionId,
            @JsonProperty("transcript_path") String transcriptPath,
            @JsonProperty("cwd")             String cwd,
            @JsonProperty("permission_mode") String permissionMode,
            @JsonProperty("hook_event_name") String hookEventName,
            @JsonProperty("tool_name")       String toolName,
            @JsonProperty("tool_input")      Object toolInput) {
        super(sessionId, transcriptPath, cwd, permissionMode, hookEventName);
        this.toolName  = toolName  != null ? toolName  : "";
        this.toolInput = toolInput != null ? toolInput : "";
    }

    public String getToolName()  { return toolName; }
    public Object getToolInput() { return toolInput; }
}
