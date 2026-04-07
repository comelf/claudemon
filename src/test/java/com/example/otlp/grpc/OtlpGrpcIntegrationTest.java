package com.example.otlp.grpc;

import com.example.otlp.support.OtlpTestBuilder;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.opentelemetry.proto.collector.logs.v1.ExportLogsServiceResponse;
import io.opentelemetry.proto.collector.logs.v1.LogsServiceGrpc;
import io.opentelemetry.proto.collector.metrics.v1.ExportMetricsServiceResponse;
import io.opentelemetry.proto.collector.metrics.v1.MetricsServiceGrpc;
import io.opentelemetry.proto.collector.trace.v1.ExportTraceServiceResponse;
import io.opentelemetry.proto.collector.trace.v1.TraceServiceGrpc;
import org.junit.jupiter.api.*;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.TestPropertySource;

import java.util.Map;
import java.util.concurrent.TimeUnit;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatNoException;

/**
 * gRPC 서버 통합 테스트 - 실제 포트(14317)로 연결하여 응답 검증
 */
@SpringBootTest
@TestPropertySource(properties = {
        "grpc.server.port=14317",
        "server.port=0"
})
@TestMethodOrder(MethodOrderer.OrderAnnotation.class)
class OtlpGrpcIntegrationTest {

    private static final int TEST_GRPC_PORT = 14317;

    private static ManagedChannel channel;
    private static LogsServiceGrpc.LogsServiceBlockingStub logsStub;
    private static MetricsServiceGrpc.MetricsServiceBlockingStub metricsStub;
    private static TraceServiceGrpc.TraceServiceBlockingStub traceStub;

    @BeforeAll
    static void setUpChannel() {
        channel = ManagedChannelBuilder.forAddress("localhost", TEST_GRPC_PORT)
                .usePlaintext()
                .build();
        logsStub   = LogsServiceGrpc.newBlockingStub(channel);
        metricsStub = MetricsServiceGrpc.newBlockingStub(channel);
        traceStub   = TraceServiceGrpc.newBlockingStub(channel);
    }

    @AfterAll
    static void shutdownChannel() throws InterruptedException {
        channel.shutdown().awaitTermination(5, TimeUnit.SECONDS);
    }

    @Test
    @Order(1)
    @DisplayName("gRPC Logs 서비스 - api_request 이벤트 수신 및 OK 응답")
    void logsService_acceptsApiRequestEvent() {
        var request = OtlpTestBuilder.buildLogsRequest("it-session-01", "claude_code.api_request", Map.of(
                "model",         "claude-sonnet-4-6",
                "cost_usd",      0.005,
                "input_tokens",  1000L,
                "output_tokens", 500L,
                "duration_ms",   2000L
        ));

        ExportLogsServiceResponse response = logsStub.export(request);

        assertThat(response).isNotNull();
        assertThat(response).isEqualTo(ExportLogsServiceResponse.getDefaultInstance());
    }

    @Test
    @Order(2)
    @DisplayName("gRPC Logs 서비스 - 5개 이벤트 타입 모두 수신")
    void logsService_acceptsAllEventTypes() {
        var events = Map.of(
                "claude_code.user_prompt",   Map.<String, Object>of("prompt_length", 30L),
                "claude_code.api_request",   Map.<String, Object>of("model", "claude-haiku-4-5", "cost_usd", 0.0001),
                "claude_code.tool_result",   Map.<String, Object>of("tool_name", "Read", "success", true),
                "claude_code.api_error",     Map.<String, Object>of("error", "timeout", "status_code", 504L),
                "claude_code.tool_decision", Map.<String, Object>of("tool_name", "Bash", "decision", "allow")
        );

        events.forEach((eventName, attrs) -> {
            var request = OtlpTestBuilder.buildLogsRequest("it-session-02", eventName, attrs);
            assertThatNoException()
                    .as("이벤트 타입: %s", eventName)
                    .isThrownBy(() -> logsStub.export(request));
        });
    }

    @Test
    @Order(3)
    @DisplayName("gRPC Metrics 서비스 - 메트릭 수신 및 OK 응답")
    void metricsService_acceptsMetricRequest() {
        var request = OtlpTestBuilder.buildMetricsRequest("claude_code.token.usage");

        ExportMetricsServiceResponse response = metricsStub.export(request);

        assertThat(response).isNotNull();
        assertThat(response).isEqualTo(ExportMetricsServiceResponse.getDefaultInstance());
    }

    @Test
    @Order(4)
    @DisplayName("gRPC Traces 서비스 - 트레이스 수신 및 OK 응답")
    void traceService_acceptsTraceRequest() {
        var request = OtlpTestBuilder.buildTraceRequest();

        ExportTraceServiceResponse response = traceStub.export(request);

        assertThat(response).isNotNull();
        assertThat(response).isEqualTo(ExportTraceServiceResponse.getDefaultInstance());
    }

    @Test
    @Order(5)
    @DisplayName("gRPC Logs - 빈 요청도 정상 처리")
    void logsService_handlesEmptyRequest() {
        var request = OtlpTestBuilder.buildLogsRequest("it-session-empty",
                "claude_code.api_request", Map.of());

        assertThatNoException().isThrownBy(() -> logsStub.export(request));
    }
}
