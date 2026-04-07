package com.example.otlp.hook.model;

import com.fasterxml.jackson.annotation.JsonProperty;

public abstract class HookEvent {

    private final String sessionId;
    private final String transcriptPath;
    private final String cwd;
    private final String permissionMode;
    private final String hookEventName;

    protected HookEvent(
            @JsonProperty("session_id")    String sessionId,
            @JsonProperty("transcript_path") String transcriptPath,
            @JsonProperty("cwd")           String cwd,
            @JsonProperty("permission_mode") String permissionMode,
            @JsonProperty("hook_event_name") String hookEventName) {
        this.sessionId      = sessionId      != null ? sessionId      : "";
        this.transcriptPath = transcriptPath != null ? transcriptPath : "";
        this.cwd            = cwd            != null ? cwd            : "";
        this.permissionMode = permissionMode != null ? permissionMode : "";
        this.hookEventName  = hookEventName  != null ? hookEventName  : "";
    }

    public String getSessionId()      { return sessionId; }
    public String getTranscriptPath() { return transcriptPath; }
    public String getCwd()            { return cwd; }
    public String getPermissionMode() { return permissionMode; }
    public String getHookEventName()  { return hookEventName; }
}
