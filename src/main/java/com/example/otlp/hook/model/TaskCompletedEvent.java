package com.example.otlp.hook.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public class TaskCompletedEvent extends HookEvent {

    private final String  taskId;
    private final boolean success;
    private final String  result;

    @JsonCreator
    public TaskCompletedEvent(
            @JsonProperty("session_id")      String  sessionId,
            @JsonProperty("transcript_path") String  transcriptPath,
            @JsonProperty("cwd")             String  cwd,
            @JsonProperty("permission_mode") String  permissionMode,
            @JsonProperty("hook_event_name") String  hookEventName,
            @JsonProperty("task_id")         String  taskId,
            @JsonProperty("success")         boolean success,
            @JsonProperty("result")          String  result) {
        super(sessionId, transcriptPath, cwd, permissionMode, hookEventName);
        this.taskId  = taskId  != null ? taskId  : "";
        this.success = success;
        this.result  = result  != null ? result  : "";
    }

    public String  getTaskId()  { return taskId; }
    public boolean isSuccess()  { return success; }
    public String  getResult()  { return result; }
}
