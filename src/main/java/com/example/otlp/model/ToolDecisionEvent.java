package com.example.otlp.model;

import java.time.Instant;

public record ToolDecisionEvent(
        String sessionId,
        String toolName,
        String decision,
        String source,
        Instant timestamp
) {}
