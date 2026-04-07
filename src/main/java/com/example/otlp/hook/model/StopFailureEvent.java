package com.example.otlp.hook.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public class StopFailureEvent extends HookEvent {

    private final String  error;
    private final Integer exitCode;

    @JsonCreator
    public StopFailureEvent(
            @JsonProperty("session_id")      String  sessionId,
            @JsonProperty("transcript_path") String  transcriptPath,
            @JsonProperty("cwd")             String  cwd,
            @JsonProperty("permission_mode") String  permissionMode,
            @JsonProperty("hook_event_name") String  hookEventName,
            @JsonProperty("error")           String  error,
            @JsonProperty("exit_code")       Integer exitCode) {
        super(sessionId, transcriptPath, cwd, permissionMode, hookEventName);
        this.error    = error != null ? error : "";
        this.exitCode = exitCode;
    }

    public String  getError()    { return error; }
    public Integer getExitCode() { return exitCode; }
}
