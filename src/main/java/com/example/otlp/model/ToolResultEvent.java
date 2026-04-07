package com.example.otlp.model;

import java.time.Instant;

public record ToolResultEvent(
        String sessionId,
        String toolName,
        boolean success,
        long durationMs,
        String decisionType,
        Instant timestamp
) {}
