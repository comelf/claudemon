package com.example.otlp.hook.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public class ConfigChangeEvent extends HookEvent {

    private final String configSource;
    private final String changeType;

    @JsonCreator
    public ConfigChangeEvent(
            @JsonProperty("session_id")      String sessionId,
            @JsonProperty("transcript_path") String transcriptPath,
            @JsonProperty("cwd")             String cwd,
            @JsonProperty("permission_mode") String permissionMode,
            @JsonProperty("hook_event_name") String hookEventName,
            @JsonProperty("config_source")   String configSource,
            @JsonProperty("change_type")     String changeType) {
        super(sessionId, transcriptPath, cwd, permissionMode, hookEventName);
        this.configSource = configSource != null ? configSource : "";
        this.changeType   = changeType   != null ? changeType   : "";
    }

    public String getConfigSource() { return configSource; }
    public String getChangeType()   { return changeType; }
}
