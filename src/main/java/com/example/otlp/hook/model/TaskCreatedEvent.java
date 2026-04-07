package com.example.otlp.hook.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public class TaskCreatedEvent extends HookEvent {

    private final String taskId;
    private final String description;

    @JsonCreator
    public TaskCreatedEvent(
            @JsonProperty("session_id")      String sessionId,
            @JsonProperty("transcript_path") String transcriptPath,
            @JsonProperty("cwd")             String cwd,
            @JsonProperty("permission_mode") String permissionMode,
            @JsonProperty("hook_event_name") String hookEventName,
            @JsonProperty("task_id")         String taskId,
            @JsonProperty("description")     String description) {
        super(sessionId, transcriptPath, cwd, permissionMode, hookEventName);
        this.taskId      = taskId      != null ? taskId      : "";
        this.description = description != null ? description : "";
    }

    public String getTaskId()      { return taskId; }
    public String getDescription() { return description; }
}
