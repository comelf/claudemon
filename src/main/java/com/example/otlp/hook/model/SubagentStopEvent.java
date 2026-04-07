package com.example.otlp.hook.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public class SubagentStopEvent extends HookEvent {

    private final String  subagentId;
    private final boolean success;

    @JsonCreator
    public SubagentStopEvent(
            @JsonProperty("session_id")      String  sessionId,
            @JsonProperty("transcript_path") String  transcriptPath,
            @JsonProperty("cwd")             String  cwd,
            @JsonProperty("permission_mode") String  permissionMode,
            @JsonProperty("hook_event_name") String  hookEventName,
            @JsonProperty("subagent_id")     String  subagentId,
            @JsonProperty("success")         boolean success) {
        super(sessionId, transcriptPath, cwd, permissionMode, hookEventName);
        this.subagentId = subagentId != null ? subagentId : "";
        this.success    = success;
    }

    public String  getSubagentId() { return subagentId; }
    public boolean isSuccess()     { return success; }
}
