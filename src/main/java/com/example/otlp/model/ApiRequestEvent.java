package com.example.otlp.model;

import java.time.Instant;

public record ApiRequestEvent(
        String sessionId,
        String model,
        double costUsd,
        long inputTokens,
        long outputTokens,
        long durationMs,
        Instant timestamp
) {}
