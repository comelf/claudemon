package com.example.otlp.hook.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

/** source: startup | resume | clear | compact */
public class SessionStartEvent extends HookEvent {

    private final String source;

    @JsonCreator
    public SessionStartEvent(
            @JsonProperty("session_id")      String sessionId,
            @JsonProperty("transcript_path") String transcriptPath,
            @JsonProperty("cwd")             String cwd,
            @JsonProperty("permission_mode") String permissionMode,
            @JsonProperty("hook_event_name") String hookEventName,
            @JsonProperty("source")          String source) {
        super(sessionId, transcriptPath, cwd, permissionMode, hookEventName);
        this.source = source != null ? source : "";
    }

    public String getSource() { return source; }
}
