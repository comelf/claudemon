package com.example.otlp.model;

import java.time.Instant;

public record ApiErrorEvent(
        String sessionId,
        String model,
        String error,
        int statusCode,
        int attempt,
        Instant timestamp
) {}
