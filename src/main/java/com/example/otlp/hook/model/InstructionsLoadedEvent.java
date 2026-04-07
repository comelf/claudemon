package com.example.otlp.hook.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public class InstructionsLoadedEvent extends HookEvent {

    private final String instructions;

    @JsonCreator
    public InstructionsLoadedEvent(
            @JsonProperty("session_id")      String sessionId,
            @JsonProperty("transcript_path") String transcriptPath,
            @JsonProperty("cwd")             String cwd,
            @JsonProperty("permission_mode") String permissionMode,
            @JsonProperty("hook_event_name") String hookEventName,
            @JsonProperty("instructions")    String instructions) {
        super(sessionId, transcriptPath, cwd, permissionMode, hookEventName);
        this.instructions = instructions != null ? instructions : "";
    }

    public String getInstructions() { return instructions; }
}
