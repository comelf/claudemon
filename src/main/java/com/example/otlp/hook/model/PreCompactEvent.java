package com.example.otlp.hook.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public class PreCompactEvent extends HookEvent {

    private final Integer contextTokens;

    @JsonCreator
    public PreCompactEvent(
            @JsonProperty("session_id")      String  sessionId,
            @JsonProperty("transcript_path") String  transcriptPath,
            @JsonProperty("cwd")             String  cwd,
            @JsonProperty("permission_mode") String  permissionMode,
            @JsonProperty("hook_event_name") String  hookEventName,
            @JsonProperty("context_tokens")  Integer contextTokens) {
        super(sessionId, transcriptPath, cwd, permissionMode, hookEventName);
        this.contextTokens = contextTokens;
    }

    public Integer getContextTokens() { return contextTokens; }
}
