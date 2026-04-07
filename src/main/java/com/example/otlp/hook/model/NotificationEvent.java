package com.example.otlp.hook.model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public class NotificationEvent extends HookEvent {

    private final String message;
    private final String notificationType;

    @JsonCreator
    public NotificationEvent(
            @JsonProperty("session_id")        String sessionId,
            @JsonProperty("transcript_path")   String transcriptPath,
            @JsonProperty("cwd")               String cwd,
            @JsonProperty("permission_mode")   String permissionMode,
            @JsonProperty("hook_event_name")   String hookEventName,
            @JsonProperty("message")           String message,
            @JsonProperty("notification_type") String notificationType) {
        super(sessionId, transcriptPath, cwd, permissionMode, hookEventName);
        this.message          = message          != null ? message          : "";
        this.notificationType = notificationType != null ? notificationType : "";
    }

    public String getMessage()          { return message; }
    public String getNotificationType() { return notificationType; }
}
