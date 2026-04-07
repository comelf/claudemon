# hook 패키지

Claude Code가 내보내는 훅 이벤트를 HTTP로 수신·처리하는 패키지.

## 흐름

```
POST /hooks/{eventType}
  └─ HookController          HTTP 수신, 타입별 @PostMapping
       └─ HookProcessor      개별 이벤트 로깅 + TurnBuffer 연동
            └─ TurnBuffer    턴 단위 집계 → 완료 시 [TURN] 로그
```

## 턴(Turn) 집계

`UserPromptSubmit` → `Stop | StopFailure` 구간을 하나의 턴으로 묶어 로깅.

```
[TURN] session=abc123 duration=1234ms promptLen=42 steps=3 result=stop(end_turn)
  ├─ PreToolUse          tool=Bash
  ├─ PostToolUse         tool=Bash success=true
  └─ Stop                reason=end_turn exitCode=0
```

### steps로 수집되는 이벤트

| 이벤트 | 수집 여부 |
|--------|-----------|
| PreToolUse / PostToolUse / PostToolUseFailure | ✅ |
| PermissionRequest / PermissionDenied | ✅ |
| SubagentStart / SubagentStop | ✅ |
| PreCompact / PostCompact | ✅ |
| 그 외 (SessionStart, Notification …) | ✅ 개별 로그만, 턴에 미포함 |

### 저장 확장 포인트

`TurnBuffer.logTurn(TurnRecord)` 내부가 확장 포인트.
현재는 로그만 출력. 추후 여기에 저장 로직 추가:

```java
private void logTurn(TurnRecord r) {
    // 로그 (현재)
    log.info("{}", buildSummary(r));

    // 추후 확장 예시
    // turnRepository.save(r);
    // eventPublisher.publish(r);
}
```

## 클래스 역할

| 클래스 | 역할 |
|--------|------|
| `HookController` | eventType별 분리된 `@PostMapping`, 미등록 이벤트는 `/{eventType}` fallback |
| `HookProcessor` | 이벤트별 로그 출력 + TurnBuffer start/addStep/finish 호출 |
| `TurnBuffer` | 진행 중인 턴을 `Map<sessionId, MutableTurn>`으로 관리, Stop 수신 시 `[TURN]` 로그 출력 |
| `TurnRecord` | 완성된 턴 데이터 record (prompt, steps, termination, duration) |
| `model/HookEvent` | 공통 필드 abstract class (session_id, cwd, permission_mode …) |
| `model/*Event` | 이벤트별 구체 클래스, `HookEvent` 상속 |
