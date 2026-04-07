package com.example.otlp.hook.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public class FileChangedEvent extends HookEvent {

    private final String filePath;
    private final String changeType;

    @JsonCreator
    public FileChangedEvent(
            @JsonProperty("session_id")      String sessionId,
            @JsonProperty("transcript_path") String transcriptPath,
            @JsonProperty("cwd")             String cwd,
            @JsonProperty("permission_mode") String permissionMode,
            @JsonProperty("hook_event_name") String hookEventName,
            @JsonProperty("file_path")       String filePath,
            @JsonProperty("change_type")     String changeType) {
        super(sessionId, transcriptPath, cwd, permissionMode, hookEventName);
        this.filePath   = filePath   != null ? filePath   : "";
        this.changeType = changeType != null ? changeType : "";
    }

    public String getFilePath()   { return filePath; }
    public String getChangeType() { return changeType; }
}
