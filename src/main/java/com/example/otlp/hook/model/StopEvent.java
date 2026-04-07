package com.example.otlp.hook.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public class StopEvent extends HookEvent {

    private final String  reason;
    private final Integer exitCode;

    @JsonCreator
    public StopEvent(
            @JsonProperty("session_id")      String  sessionId,
            @JsonProperty("transcript_path") String  transcriptPath,
            @JsonProperty("cwd")             String  cwd,
            @JsonProperty("permission_mode") String  permissionMode,
            @JsonProperty("hook_event_name") String  hookEventName,
            @JsonProperty("stop_reason")     String  reason,
            @JsonProperty("exit_code")       Integer exitCode) {
        super(sessionId, transcriptPath, cwd, permissionMode, hookEventName);
        this.reason   = reason != null ? reason : "";
        this.exitCode = exitCode;
    }

    public String  getReason()   { return reason; }
    public Integer getExitCode() { return exitCode; }
}
