package com.example.otlp.hook.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public class PermissionRequestEvent extends HookEvent {

    private final String toolName;
    private final String permission;

    @JsonCreator
    public PermissionRequestEvent(
            @JsonProperty("session_id")      String sessionId,
            @JsonProperty("transcript_path") String transcriptPath,
            @JsonProperty("cwd")             String cwd,
            @JsonProperty("permission_mode") String permissionMode,
            @JsonProperty("hook_event_name") String hookEventName,
            @JsonProperty("tool_name")       String toolName,
            @JsonProperty("permission")      String permission) {
        super(sessionId, transcriptPath, cwd, permissionMode, hookEventName);
        this.toolName   = toolName   != null ? toolName   : "";
        this.permission = permission != null ? permission : "";
    }

    public String getToolName()   { return toolName; }
    public String getPermission() { return permission; }
}
