package com.example.otlp.hook.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public class ElicitationResultEvent extends HookEvent {

    private final String result;

    @JsonCreator
    public ElicitationResultEvent(
            @JsonProperty("session_id")      String sessionId,
            @JsonProperty("transcript_path") String transcriptPath,
            @JsonProperty("cwd")             String cwd,
            @JsonProperty("permission_mode") String permissionMode,
            @JsonProperty("hook_event_name") String hookEventName,
            @JsonProperty("result")          String result) {
        super(sessionId, transcriptPath, cwd, permissionMode, hookEventName);
        this.result = result != null ? result : "";
    }

    public String getResult() { return result; }
}
