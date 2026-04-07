package com.example.otlp.hook.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public class UserPromptSubmitEvent extends HookEvent {

    private final String prompt;

    @JsonCreator
    public UserPromptSubmitEvent(
            @JsonProperty("session_id")      String sessionId,
            @JsonProperty("transcript_path") String transcriptPath,
            @JsonProperty("cwd")             String cwd,
            @JsonProperty("permission_mode") String permissionMode,
            @JsonProperty("hook_event_name") String hookEventName,
            @JsonProperty("prompt")          String prompt) {
        super(sessionId, transcriptPath, cwd, permissionMode, hookEventName);
        this.prompt = prompt != null ? prompt : "";
    }

    public String getPrompt() { return prompt; }
}
