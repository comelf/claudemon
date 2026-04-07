package com.example.otlp.hook.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public class WorktreeCreateEvent extends HookEvent {

    private final String worktreePath;
    private final String branch;

    @JsonCreator
    public WorktreeCreateEvent(
            @JsonProperty("session_id")      String sessionId,
            @JsonProperty("transcript_path") String transcriptPath,
            @JsonProperty("cwd")             String cwd,
            @JsonProperty("permission_mode") String permissionMode,
            @JsonProperty("hook_event_name") String hookEventName,
            @JsonProperty("worktree_path")   String worktreePath,
            @JsonProperty("branch")          String branch) {
        super(sessionId, transcriptPath, cwd, permissionMode, hookEventName);
        this.worktreePath = worktreePath != null ? worktreePath : "";
        this.branch       = branch       != null ? branch       : "";
    }

    public String getWorktreePath() { return worktreePath; }
    public String getBranch()       { return branch; }
}
