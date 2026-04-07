package com.example.otlp.hook.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public class PostCompactEvent extends HookEvent {

    private final Integer tokensBefore;
    private final Integer tokensAfter;

    @JsonCreator
    public PostCompactEvent(
            @JsonProperty("session_id")      String  sessionId,
            @JsonProperty("transcript_path") String  transcriptPath,
            @JsonProperty("cwd")             String  cwd,
            @JsonProperty("permission_mode") String  permissionMode,
            @JsonProperty("hook_event_name") String  hookEventName,
            @JsonProperty("tokens_before")   Integer tokensBefore,
            @JsonProperty("tokens_after")    Integer tokensAfter) {
        super(sessionId, transcriptPath, cwd, permissionMode, hookEventName);
        this.tokensBefore = tokensBefore;
        this.tokensAfter  = tokensAfter;
    }

    public Integer getTokensBefore() { return tokensBefore; }
    public Integer getTokensAfter()  { return tokensAfter; }
}
