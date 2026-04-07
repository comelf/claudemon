package com.example.otlp.hook;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import org.junit.jupiter.api.*;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.*;
import org.springframework.test.context.TestPropertySource;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Hook REST API 통합 테스트 - 실제 서버를 띄우고 각 이벤트 엔드포인트 검증
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@TestPropertySource(properties = "grpc.server.port=14318")
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class HookApiIntegrationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate rest;

    private ListAppender<ILoggingEvent> logCapture;

    @BeforeEach
    void attachLogCapture() {
        logCapture = new ListAppender<>();
        logCapture.start();
        ((Logger) LoggerFactory.getLogger(HookProcessor.class)).addAppender(logCapture);
    }

    @AfterEach
    void detachLogCapture() {
        ((Logger) LoggerFactory.getLogger(HookProcessor.class)).detachAppender(logCapture);
    }

    // ── PreToolUse ────────────────────────────────────────────────────────────

    @Test
    @Order(1)
    @DisplayName("PreToolUse — tool_name·tool_input 수신 및 로그 출력")
    void preToolUse() {
        var payload = Map.of(
                "session_id", "it-s01",
                "tool_name",  "Bash",
                "tool_input", Map.of("command", "ls -la")
        );

        ResponseEntity<Void> res = post("PreToolUse", payload);

        assertThat(res.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        assertLogContains("[HOOK/PreToolUse]", "it-s01", "Bash");
    }

    // ── PostToolUse ───────────────────────────────────────────────────────────

    @Test
    @Order(2)
    @DisplayName("PostToolUse — success=true 응답 포함 수신")
    void postToolUse() {
        var payload = Map.of(
                "session_id",    "it-s01",
                "tool_name",     "Read",
                "tool_input",    Map.of("file_path", "/tmp/test.txt"),
                "tool_response", Map.of("output", "hello"),
                "success",       true
        );

        ResponseEntity<Void> res = post("PostToolUse", payload);

        assertThat(res.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        assertLogContains("[HOOK/PostToolUse]", "Read", "true");
    }

    // ── PostToolUseFailure ────────────────────────────────────────────────────

    @Test
    @Order(3)
    @DisplayName("PostToolUseFailure — error 메시지 수신 및 WARN 로그")
    void postToolUseFailure() {
        var payload = Map.of(
                "session_id", "it-s01",
                "tool_name",  "Bash",
                "error",      "permission denied"
        );

        ResponseEntity<Void> res = post("PostToolUseFailure", payload);

        assertThat(res.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        assertWarnLogContains("[HOOK/PostToolUseFailure]", "permission denied");
    }

    // ── UserPromptSubmit ──────────────────────────────────────────────────────

    @Test
    @Order(4)
    @DisplayName("UserPromptSubmit — prompt 내용 및 길이 로그 출력")
    void userPromptSubmit() {
        var payload = Map.of(
                "session_id", "it-s02",
                "prompt",     "전체 코드 리뷰해줘"
        );

        ResponseEntity<Void> res = post("UserPromptSubmit", payload);

        assertThat(res.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        assertLogContains("[HOOK/UserPromptSubmit]", "전체 코드 리뷰해줘");
    }

    // ── Stop ──────────────────────────────────────────────────────────────────

    @Test
    @Order(5)
    @DisplayName("Stop — reason·exitCode 수신")
    void stop() {
        var payload = Map.of(
                "session_id", "it-s02",
                "reason",     "user_exit",
                "exit_code",  0
        );

        ResponseEntity<Void> res = post("Stop", payload);

        assertThat(res.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        assertLogContains("[HOOK/Stop]", "user_exit");
    }

    // ── SubagentStart ─────────────────────────────────────────────────────────

    @Test
    @Order(6)
    @DisplayName("SubagentStart — subagentId·task 수신")
    void subagentStart() {
        var payload = Map.of(
                "session_id",  "it-s03",
                "subagent_id", "sub-99",
                "task",        "파일 탐색"
        );

        ResponseEntity<Void> res = post("SubagentStart", payload);

        assertThat(res.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        assertLogContains("[HOOK/SubagentStart]", "sub-99", "파일 탐색");
    }

    // ── SubagentStop ──────────────────────────────────────────────────────────

    @Test
    @Order(7)
    @DisplayName("SubagentStop — success 여부 수신")
    void subagentStop() {
        var payload = Map.of(
                "session_id",  "it-s03",
                "subagent_id", "sub-99",
                "success",     true
        );

        ResponseEntity<Void> res = post("SubagentStop", payload);

        assertThat(res.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        assertLogContains("[HOOK/SubagentStop]", "sub-99", "true");
    }

    // ── PreCompact ────────────────────────────────────────────────────────────

    @Test
    @Order(8)
    @DisplayName("PreCompact — context_tokens 수신")
    void preCompact() {
        var payload = Map.of(
                "session_id",     "it-s04",
                "context_tokens", 95000
        );

        ResponseEntity<Void> res = post("PreCompact", payload);

        assertThat(res.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        assertLogContains("[HOOK/PreCompact]", "95000");
    }

    // ── PostCompact ───────────────────────────────────────────────────────────

    @Test
    @Order(9)
    @DisplayName("PostCompact — tokens_before/after 수신")
    void postCompact() {
        var payload = Map.of(
                "session_id",    "it-s04",
                "tokens_before", 95000,
                "tokens_after",  12000
        );

        ResponseEntity<Void> res = post("PostCompact", payload);

        assertThat(res.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        assertLogContains("[HOOK/PostCompact]", "95000", "12000");
    }

    // ── PermissionRequest ─────────────────────────────────────────────────────

    @Test
    @Order(10)
    @DisplayName("PermissionRequest — tool·permission 수신 및 WARN 로그")
    void permissionRequest() {
        var payload = Map.of(
                "session_id", "it-s05",
                "tool_name",  "Bash",
                "permission", "execute"
        );

        ResponseEntity<Void> res = post("PermissionRequest", payload);

        assertThat(res.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        assertWarnLogContains("[HOOK/PermissionRequest]", "execute");
    }

    // ── Elicitation ───────────────────────────────────────────────────────────

    @Test
    @Order(11)
    @DisplayName("Elicitation — message 수신")
    void elicitation() {
        var payload = Map.of(
                "session_id", "it-s06",
                "message",    "계속 진행할까요?"
        );

        ResponseEntity<Void> res = post("Elicitation", payload);

        assertThat(res.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        assertLogContains("[HOOK/Elicitation]", "계속 진행할까요?");
    }

    // ── ElicitationResult ─────────────────────────────────────────────────────

    @Test
    @Order(12)
    @DisplayName("ElicitationResult — result 수신")
    void elicitationResult() {
        var payload = Map.of(
                "session_id", "it-s06",
                "result",     "yes"
        );

        ResponseEntity<Void> res = post("ElicitationResult", payload);

        assertThat(res.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        assertLogContains("[HOOK/ElicitationResult]", "yes");
    }

    // ── InstructionsLoaded ────────────────────────────────────────────────────

    @Test
    @Order(13)
    @DisplayName("InstructionsLoaded — instructionsLength 출력")
    void instructionsLoaded() {
        var payload = Map.of(
                "session_id",   "it-s07",
                "instructions", "# CLAUDE.md\n\n## 기본 규칙"
        );

        ResponseEntity<Void> res = post("InstructionsLoaded", payload);

        assertThat(res.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
        assertLogContains("[HOOK/InstructionsLoaded]");
    }

    // ── 빈 payload ────────────────────────────────────────────────────────────

    @Test
    @Order(14)
    @DisplayName("payload 없이 호출해도 500 없음")
    void emptyPayload() {
        HttpHeaders headers = new HttpHeaders();
        headers.setContentType(MediaType.APPLICATION_JSON);
        HttpEntity<String> entity = new HttpEntity<>("{}", headers);

        ResponseEntity<Void> res = rest.exchange(
                url("UnknownEvent"), HttpMethod.POST, entity, Void.class);

        assertThat(res.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);
    }

    // ── 헬퍼 ─────────────────────────────────────────────────────────────────

    private ResponseEntity<Void> post(String eventType, Object payload) {
        return rest.postForEntity(url(eventType), payload, Void.class);
    }

    private String url(String eventType) {
        return "http://localhost:" + port + "/hooks/" + eventType;
    }

    private void assertLogContains(String... texts) {
        for (String text : texts) {
            assertThat(logCapture.list)
                    .as("로그에 '%s' 포함 여부", text)
                    .anyMatch(e -> e.getFormattedMessage().contains(text));
        }
    }

    private void assertWarnLogContains(String... texts) {
        for (String text : texts) {
            assertThat(logCapture.list)
                    .as("WARN 로그에 '%s' 포함 여부", text)
                    .anyMatch(e -> e.getLevel().toString().equals("WARN")
                               && e.getFormattedMessage().contains(text));
        }
    }
}
