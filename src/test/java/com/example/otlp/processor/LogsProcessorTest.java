package com.example.otlp.processor;

import ch.qos.logback.classic.Logger;
import ch.qos.logback.classic.spi.ILoggingEvent;
import ch.qos.logback.core.read.ListAppender;
import com.example.otlp.support.OtlpTestBuilder;
import org.junit.jupiter.api.*;
import org.slf4j.LoggerFactory;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNoException;

class LogsProcessorTest {

    private LogsProcessor processor;
    private ListAppender<ILoggingEvent> logCapture;

    @BeforeEach
    void setUp() {
        processor = new LogsProcessor();

        Logger logger = (Logger) LoggerFactory.getLogger(LogsProcessor.class);
        logCapture = new ListAppender<>();
        logCapture.start();
        logger.addAppender(logCapture);
    }

    @AfterEach
    void tearDown() {
        Logger logger = (Logger) LoggerFactory.getLogger(LogsProcessor.class);
        logger.detachAppender(logCapture);
    }

    @Test
    @DisplayName("claude_code.api_request 이벤트 파싱 및 콘솔 출력")
    void parseApiRequestEvent() {
        var request = OtlpTestBuilder.buildLogsRequest("session-001", "claude_code.api_request", Map.of(
                "model",         "claude-sonnet-4-6",
                "cost_usd",      0.001234,
                "input_tokens",  500L,
                "output_tokens", 200L,
                "duration_ms",   1234L
        ));

        processor.process(request);

        assertLogContains("[API_REQUEST]");
        assertLogContains("session-001");
        assertLogContains("claude-sonnet-4-6");
        assertLogContains("500");
        assertLogContains("200");
    }

    @Test
    @DisplayName("claude_code.user_prompt 이벤트 파싱 및 콘솔 출력")
    void parseUserPromptEvent() {
        var request = OtlpTestBuilder.buildLogsRequest("session-002", "claude_code.user_prompt", Map.of(
                "prompt_length", 42L,
                "prompt",        "Hello Claude"
        ));

        processor.process(request);

        assertLogContains("[USER_PROMPT]");
        assertLogContains("session-002");
        assertLogContains("42");
        assertLogContains("Hello Claude");
    }

    @Test
    @DisplayName("claude_code.tool_result 이벤트 파싱 및 콘솔 출력")
    void parseToolResultEvent() {
        var request = OtlpTestBuilder.buildLogsRequest("session-003", "claude_code.tool_result", Map.of(
                "tool_name",    "Bash",
                "success",      true,
                "duration_ms",  500L,
                "decision_type", "auto"
        ));

        processor.process(request);

        assertLogContains("[TOOL_RESULT]");
        assertLogContains("Bash");
        assertLogContains("true");
        assertLogContains("auto");
    }

    @Test
    @DisplayName("claude_code.api_error 이벤트 파싱 및 콘솔 출력")
    void parseApiErrorEvent() {
        var request = OtlpTestBuilder.buildLogsRequest("session-004", "claude_code.api_error", Map.of(
                "model",       "claude-sonnet-4-6",
                "error",       "rate_limit_exceeded",
                "status_code", 429L,
                "attempt",     2L
        ));

        processor.process(request);

        assertLogContains("[API_ERROR]");
        assertLogContains("429");
        assertLogContains("rate_limit_exceeded");
    }

    @Test
    @DisplayName("claude_code.tool_decision 이벤트 파싱 및 콘솔 출력")
    void parseToolDecisionEvent() {
        var request = OtlpTestBuilder.buildLogsRequest("session-005", "claude_code.tool_decision", Map.of(
                "tool_name", "Edit",
                "decision",  "allow",
                "source",    "rule"
        ));

        processor.process(request);

        assertLogContains("[TOOL_DECISION]");
        assertLogContains("Edit");
        assertLogContains("allow");
        assertLogContains("rule");
    }

    @Test
    @DisplayName("알 수 없는 이벤트는 무시")
    void ignoreUnknownEvent() {
        var request = OtlpTestBuilder.buildLogsRequest("session-999", "some.other.event", Map.of());

        assertThatNoException().isThrownBy(() -> processor.process(request));

        boolean hasKnownTag = logCapture.list.stream()
                .anyMatch(e -> {
                    String msg = e.getFormattedMessage();
                    return msg.contains("[API_REQUEST]") || msg.contains("[USER_PROMPT]")
                            || msg.contains("[TOOL_RESULT]") || msg.contains("[API_ERROR]")
                            || msg.contains("[TOOL_DECISION]");
                });
        assertThat(hasKnownTag).isFalse();
    }

    @Test
    @DisplayName("빈 요청 처리 시 예외 없음")
    void handleEmptyRequest() {
        var request = OtlpTestBuilder.buildLogsRequest("session-empty", "claude_code.api_request",
                Map.of());

        assertThatNoException().isThrownBy(() -> processor.process(request));
        assertLogContains("[API_REQUEST]");
    }

    @Test
    @DisplayName("Resource에 session.id 없을 때 unknown 처리")
    void handleMissingSessionId() {
        // sessionId를 빈 문자열로 전달하면 OtlpTestBuilder가 session.id를 추가하지 않음
        var request = OtlpTestBuilder.buildLogsRequest("", "claude_code.api_request", Map.of(
                "model", "test-model"
        ));

        assertThatNoException().isThrownBy(() -> processor.process(request));
        assertLogContains("unknown");
    }

    // --- 헬퍼 ---

    private void assertLogContains(String text) {
        assertThat(logCapture.list)
                .as("로그에 '%s' 포함 여부", text)
                .anyMatch(e -> e.getFormattedMessage().contains(text));
    }
}
