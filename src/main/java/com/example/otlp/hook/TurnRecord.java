package com.example.otlp.hook;

import com.example.otlp.hook.model.HookEvent;

import java.time.Instant;
import java.util.List;

/**
 * prompt — UserPromptSubmitEvent(Hook) 또는 PromptEvent(OTLP) 중 먼저 도착한 것
 * steps  — HookEvent 또는 OTLP model 이벤트 혼재 가능
 */
public record TurnRecord(
        String sessionId,
        Object prompt,
        List<Object> steps,
        HookEvent termination,
        Instant startedAt,
        Instant finishedAt
) {
    public long durationMs() {
        return finishedAt.toEpochMilli() - startedAt.toEpochMilli();
    }
}
