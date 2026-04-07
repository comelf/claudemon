package com.example.otlp.hook.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public class TeammateIdleEvent extends HookEvent {

    private final String teammateId;

    @JsonCreator
    public TeammateIdleEvent(
            @JsonProperty("session_id")      String sessionId,
            @JsonProperty("transcript_path") String transcriptPath,
            @JsonProperty("cwd")             String cwd,
            @JsonProperty("permission_mode") String permissionMode,
            @JsonProperty("hook_event_name") String hookEventName,
            @JsonProperty("teammate_id")     String teammateId) {
        super(sessionId, transcriptPath, cwd, permissionMode, hookEventName);
        this.teammateId = teammateId != null ? teammateId : "";
    }

    public String getTeammateId() { return teammateId; }
}
