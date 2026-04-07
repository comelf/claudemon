package com.example.otlp.hook.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public class SessionEndEvent extends HookEvent {

    private final String reason;

    @JsonCreator
    public SessionEndEvent(
            @JsonProperty("session_id")      String sessionId,
            @JsonProperty("transcript_path") String transcriptPath,
            @JsonProperty("cwd")             String cwd,
            @JsonProperty("permission_mode") String permissionMode,
            @JsonProperty("hook_event_name") String hookEventName,
            @JsonProperty("reason")          String reason) {
        super(sessionId, transcriptPath, cwd, permissionMode, hookEventName);
        this.reason = reason != null ? reason : "";
    }

    public String getReason() { return reason; }
}
