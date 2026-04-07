package com.example.otlp.model;

import java.time.Instant;

public record PromptEvent(
        String sessionId,
        long promptLength,
        String prompt,
        Instant timestamp
) {}
