package com.example.otlp.hook.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public class CwdChangedEvent extends HookEvent {

    private final String oldCwd;

    @JsonCreator
    public CwdChangedEvent(
            @JsonProperty("session_id")      String sessionId,
            @JsonProperty("transcript_path") String transcriptPath,
            @JsonProperty("cwd")             String cwd,
            @JsonProperty("permission_mode") String permissionMode,
            @JsonProperty("hook_event_name") String hookEventName,
            @JsonProperty("old_cwd")         String oldCwd) {
        super(sessionId, transcriptPath, cwd, permissionMode, hookEventName);
        this.oldCwd = oldCwd != null ? oldCwd : "";
    }

    /** 변경 전 디렉토리 */
    public String getOldCwd() { return oldCwd; }

    /** 변경 후 디렉토리 — 공통 필드 cwd */
    public String getNewCwd() { return getCwd(); }
}
