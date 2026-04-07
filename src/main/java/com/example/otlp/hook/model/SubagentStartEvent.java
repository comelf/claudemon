package com.example.otlp.hook.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public class SubagentStartEvent extends HookEvent {

    private final String subagentId;
    private final String task;

    @JsonCreator
    public SubagentStartEvent(
            @JsonProperty("session_id")      String sessionId,
            @JsonProperty("transcript_path") String transcriptPath,
            @JsonProperty("cwd")             String cwd,
            @JsonProperty("permission_mode") String permissionMode,
            @JsonProperty("hook_event_name") String hookEventName,
            @JsonProperty("subagent_id")     String subagentId,
            @JsonProperty("task")            String task) {
        super(sessionId, transcriptPath, cwd, permissionMode, hookEventName);
        this.subagentId = subagentId != null ? subagentId : "";
        this.task       = task       != null ? task       : "";
    }

    public String getSubagentId() { return subagentId; }
    public String getTask()       { return task; }
}
