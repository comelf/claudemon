package com.example.otlp.hook.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public class WorktreeRemoveEvent extends HookEvent {

    private final String worktreePath;

    @JsonCreator
    public WorktreeRemoveEvent(
            @JsonProperty("session_id")      String sessionId,
            @JsonProperty("transcript_path") String transcriptPath,
            @JsonProperty("cwd")             String cwd,
            @JsonProperty("permission_mode") String permissionMode,
            @JsonProperty("hook_event_name") String hookEventName,
            @JsonProperty("worktree_path")   String worktreePath) {
        super(sessionId, transcriptPath, cwd, permissionMode, hookEventName);
        this.worktreePath = worktreePath != null ? worktreePath : "";
    }

    public String getWorktreePath() { return worktreePath; }
}
