package com.example.otlp.hook.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public class ElicitationEvent extends HookEvent {

    private final String message;

    @JsonCreator
    public ElicitationEvent(
            @JsonProperty("session_id")      String sessionId,
            @JsonProperty("transcript_path") String transcriptPath,
            @JsonProperty("cwd")             String cwd,
            @JsonProperty("permission_mode") String permissionMode,
            @JsonProperty("hook_event_name") String hookEventName,
            @JsonProperty("message")         String message) {
        super(sessionId, transcriptPath, cwd, permissionMode, hookEventName);
        this.message = message != null ? message : "";
    }

    public String getMessage() { return message; }
}
