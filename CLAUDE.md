# claudemon — Claude Code OTLP Receiver

Claude Code CLI가 내보내는 OpenTelemetry 데이터를 수신·파싱하는 Java gRPC 서버.

## 스택
- Java 21 / Spring Boot 3.3.4 / Maven
- `net.devh:grpc-server-spring-boot-starter:3.1.0.RELEASE` — gRPC 서버
- `io.opentelemetry.proto:opentelemetry-proto:1.3.2-alpha` — OTLP 프로토버프 스키마
- protobuf-java **3.25.3** 고정 필수 (grpc reflection 충돌 방지)

## 포트
| 포트 | 용도 |
|------|------|
| 4317 | OTLP/gRPC |
| 8080 | Spring Boot HTTP — Hook REST API (`POST /hooks/{eventType}`) |

## 주요 클래스
| 클래스 | 역할 |
|--------|------|
| `grpc/OtlpLogsGrpcService` | claude_code.* 이벤트 수신 |
| `grpc/OtlpMetricsGrpcService` | 메트릭 수신 |
| `grpc/OtlpTracesGrpcService` | 트레이스 수신 |
| `processor/LogsProcessor` | 5개 이벤트 파싱 → 콘솔 출력 |
| `model/*Event` | Java record 이벤트 모델 |
| `hook/HookController` | Claude Code 훅 이벤트 REST 수신 (`POST /hooks/{eventType}`) |
| `hook/HookProcessor` | 13개 훅 이벤트 파싱 → 콘솔 출력 |
| `ClaudemonEnvironment` | 홈 디렉토리 결정 (`CLAUDEMON_HOME_DIR`) |

## 파싱 이벤트 
`event.name` 속성 기준으로 분기:
- `claude_code.api_request` — model, cost_usd, input/output_tokens, duration_ms
- `claude_code.user_prompt` — prompt_length, prompt
- `claude_code.tool_result` — tool_name, success, duration_ms, decision_type
- `claude_code.api_error` — model, error, status_code, attempt
- `claude_code.tool_decision` — tool_name, decision, source

## 실행
```bash
mvn spring-boot:run
```

## Claude Code 연동
```bash
export CLAUDE_CODE_ENABLE_TELEMETRY=1
export OTEL_LOGS_EXPORTER=otlp           # 이벤트 전송 활성화 (필수)
export OTEL_METRICS_EXPORTER=otlp        # 메트릭 전송 활성화
export OTEL_EXPORTER_OTLP_PROTOCOL=grpc
export OTEL_EXPORTER_OTLP_ENDPOINT=http://localhost:4317
claude
```

### 선택 옵션
```bash
export OTEL_LOG_USER_PROMPTS=1           # prompt 내용 포함 (기본: 길이만)
export OTEL_METRIC_EXPORT_INTERVAL=10000 # 메트릭 주기 단축 (기본 60초 → 10초)
```

### console로 먼저 확인 (디버그용)
```bash
export CLAUDE_CODE_ENABLE_TELEMETRY=1
export OTEL_LOGS_EXPORTER=console
claude
```

## Hook 연동

Claude Code 훅 이벤트(PreToolUse, PostToolUse 등)를 HTTP로 수신하여 로깅.

### 훅 설치 흐름

```
install-hooks.sh 실행
  ├─ notify.sh → ~/.claudemon/hooks/notify.sh 복사
  ├─ settings.json → $CLAUDEMON_HOME_DIR 참조로 훅 등록
  └─ ~/.zshrc → export CLAUDEMON_HOME_DIR="/Users/woo/.claudemon" 추가

source ~/.zshrc   ← 즉시 적용
claude            ← $CLAUDEMON_HOME_DIR 환경변수 확장 → notify.sh 정상 호출
```

### 설치
```bash
bash hooks/install-hooks.sh
source ~/.zshrc
```

### 홈 디렉토리 결정 규칙 (`ClaudemonEnvironment`)

| 환경변수 | 결과 경로 |
|---------|-----------|
| 미설정 | `~/.claudemon/` |
| `CLAUDEMON_WORKSPACE_NAME=dev` | `~/.claudemon-dev/` |
| `CLAUDEMON_HOME_DIR=/custom/path` | `/custom/path/` |

우선순위: `CLAUDEMON_HOME_DIR` 직접 지정 > workspace 기반 자동 생성

### 수신 이벤트 (`POST /hooks/{eventType}`)

| 이벤트 | 로그 레벨 | 주요 필드 |
|--------|-----------|-----------|
| `PreToolUse` | INFO | tool_name, tool_input |
| `PostToolUse` | INFO | tool_name, success, tool_response |
| `PostToolUseFailure` | WARN | tool_name, error |
| `UserPromptSubmit` | INFO | prompt, promptLength |
| `Stop` | INFO | reason, exit_code |
| `SubagentStart` | INFO | subagent_id, task |
| `SubagentStop` | INFO | subagent_id, success |
| `PreCompact` | INFO | context_tokens |
| `PostCompact` | INFO | tokens_before, tokens_after |
| `PermissionRequest` | WARN | tool_name, permission |
| `Elicitation` | INFO | message |
| `ElicitationResult` | INFO | result |
| `InstructionsLoaded` | INFO | instructionsLength |

### hooks/ 디렉토리

```
hooks/
├── notify.sh        ← Claude Code 훅 → HTTP POST 전달 (stdin JSON 수신)
└── install-hooks.sh ← settings.json + .zshrc 자동 설정
```

`notify.sh`는 서버 미기동 시에도 `|| true`로 Claude Code 실행에 영향 없음.
`$CLAUDEMON_HOME_DIR/config` 파일에 `CLAUDEMON_URL=http://...` 설정 시 서버 주소 변경 가능.

## 2. Java OOP 원칙

### 불변성
- 생성자 주입 필드는 **`final`**
- DTO·결과 객체는 **`record`** 사용 (Java 8 호환 모듈 제외)

### 단일 책임
- 메서드는 한 가지 일만 — 20줄 초과 시 분리 고려
- Controller는 HTTP 변환만, Service는 비즈니스만, Util은 순수 변환만
- **Service에 `HttpServletRequest`·`ResponseEntity` 금지**

### 상속보다 구성
- 구현체가 하나인 Service 인터페이스 금지 — `XxxServiceImpl` 패턴 사용 안 함
- 공통 로직은 주입받은 util로 처리 (부모 클래스 상속 지양)

### 캡슐화
- 필드는 항상 **`private`**
- 외부에서 실제로 쓰이는 접근자만 생성
- 매직 리터럴 금지 → `private static final` 상수로 추출

### 생성 패턴
- **Singleton**: `getInstance()` 정적 팩토리 메서드 사용
```java
public static synchronized Configure getInstance() {
    if (instance == null) instance = new Configure();
    return instance;
}
```
- **Builder**: 파라미터 4개 이상이면 Builder 패턴 적용
```java
AlertConfig config = AlertConfig.builder()
    .threshold(100)
    .interval(5000)
    .enabled(true)
    .build();
```

### 타입·null 처리
- `Optional`은 **반환 타입으로만** — 파라미터·필드 사용 금지
- `null` 반환 지양 — 빈 컬렉션·`Optional`·명시적 결과 객체로 표현
- raw 타입 금지 — `List<Foo>`, `Map<String, Bar>` 명시

## 3. 클래스 구조

### Controller·Service에 inner class 금지

```
// ❌
public class SomeService {
    public enum ResultType { ... }
    public record ResultObject(...) { ... }
}

// ✅
ResultObject.java   ← record + 관련 enum 포함
SomeService.java    ← ResultObject 참조만
```

**예외**: 해당 클래스에서만 쓰이는 1~2줄짜리 static nested DTO.
다른 클래스에서 참조하기 시작하면 즉시 분리.

### Helper 메서드 분리 기준

`util/` 패키지로 분리:
- 동일 로직이 2곳 이상 등장
- HTTP·URL·String·날짜 등 도메인 무관 변환·검증 로직
- 순수 함수 형태 (입출력만 있고 부수효과 없음)

그대로 둬도 되는 경우:
- 해당 클래스 비즈니스 흐름에서만 의미 있는 `private` 메서드
- 호출부가 1곳이고 도메인 지식 없이 이해 불가한 경우

[claude code hook guide
https://code.claude.com/docs/en/hooks.md]()

