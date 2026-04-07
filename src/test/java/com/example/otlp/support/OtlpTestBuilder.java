package com.example.otlp.support;

import io.opentelemetry.proto.collector.logs.v1.ExportLogsServiceRequest;
import io.opentelemetry.proto.collector.metrics.v1.ExportMetricsServiceRequest;
import io.opentelemetry.proto.collector.trace.v1.ExportTraceServiceRequest;
import io.opentelemetry.proto.common.v1.AnyValue;
import io.opentelemetry.proto.common.v1.KeyValue;
import io.opentelemetry.proto.logs.v1.LogRecord;
import io.opentelemetry.proto.logs.v1.ResourceLogs;
import io.opentelemetry.proto.logs.v1.ScopeLogs;
import io.opentelemetry.proto.metrics.v1.Metric;
import io.opentelemetry.proto.metrics.v1.NumberDataPoint;
import io.opentelemetry.proto.metrics.v1.ResourceMetrics;
import io.opentelemetry.proto.metrics.v1.ScopeMetrics;
import io.opentelemetry.proto.metrics.v1.Sum;
import io.opentelemetry.proto.resource.v1.Resource;
import io.opentelemetry.proto.trace.v1.ResourceSpans;
import io.opentelemetry.proto.trace.v1.ScopeSpans;
import io.opentelemetry.proto.trace.v1.Span;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * OTLP 프로토버프 요청 생성 헬퍼 (테스트 전용)
 */
public class OtlpTestBuilder {

    /**
     * @param sessionId 빈 문자열이면 resource에 session.id를 추가하지 않음 (missing-session-id 시나리오)
     */
    public static ExportLogsServiceRequest buildLogsRequest(String sessionId,
                                                             String eventName,
                                                             Map<String, Object> attrs) {
        List<KeyValue> attrKvs = buildAttributes(eventName, attrs);

        LogRecord logRecord = LogRecord.newBuilder()
                .setTimeUnixNano(Instant.now().toEpochMilli() * 1_000_000L)
                .addAllAttributes(attrKvs)
                .build();

        Resource.Builder resourceBuilder = Resource.newBuilder()
                .addAttributes(kv("service.name", "claude-code"));
        if (sessionId != null && !sessionId.isEmpty()) {
            resourceBuilder.addAttributes(kv("session.id", sessionId));
        }

        return ExportLogsServiceRequest.newBuilder()
                .addResourceLogs(ResourceLogs.newBuilder()
                        .setResource(resourceBuilder.build())
                        .addScopeLogs(ScopeLogs.newBuilder()
                                .addLogRecords(logRecord)
                                .build())
                        .build())
                .build();
    }

    public static ExportMetricsServiceRequest buildMetricsRequest(String metricName) {
        NumberDataPoint dataPoint = NumberDataPoint.newBuilder()
                .setAsDouble(1.23)
                .setTimeUnixNano(Instant.now().toEpochMilli() * 1_000_000L)
                .build();

        Metric metric = Metric.newBuilder()
                .setName(metricName)
                .setSum(Sum.newBuilder()
                        .addDataPoints(dataPoint)
                        .build())
                .build();

        return ExportMetricsServiceRequest.newBuilder()
                .addResourceMetrics(ResourceMetrics.newBuilder()
                        .addScopeMetrics(ScopeMetrics.newBuilder()
                                .addMetrics(metric)
                                .build())
                        .build())
                .build();
    }

    public static ExportTraceServiceRequest buildTraceRequest() {
        Span span = Span.newBuilder()
                .setName("test-span")
                .build();

        return ExportTraceServiceRequest.newBuilder()
                .addResourceSpans(ResourceSpans.newBuilder()
                        .addScopeSpans(ScopeSpans.newBuilder()
                                .addSpans(span)
                                .build())
                        .build())
                .build();
    }

    // --- 내부 헬퍼 ---

    private static List<KeyValue> buildAttributes(String eventName, Map<String, Object> attrs) {
        List<KeyValue> list = new ArrayList<>();
        list.add(KeyValue.newBuilder().setKey("event.name")
                .setValue(AnyValue.newBuilder().setStringValue(eventName))
                .build());
        attrs.forEach((k, v) -> list.add(kvBuilder(k, v)));
        return list;
    }

    private static KeyValue kvBuilder(String key, Object value) {
        var builder = KeyValue.newBuilder().setKey(key);
        if (value instanceof String s) {
            builder.setValue(AnyValue.newBuilder().setStringValue(s));
        } else if (value instanceof Long l) {
            builder.setValue(AnyValue.newBuilder().setIntValue(l));
        } else if (value instanceof Integer i) {
            builder.setValue(AnyValue.newBuilder().setIntValue(i));
        } else if (value instanceof Double d) {
            builder.setValue(AnyValue.newBuilder().setDoubleValue(d));
        } else if (value instanceof Boolean b) {
            builder.setValue(AnyValue.newBuilder().setBoolValue(b));
        } else {
            throw new IllegalArgumentException(
                    "지원하지 않는 attribute 타입: key=" + key + " type=" + value.getClass().getSimpleName());
        }
        return builder.build();
    }

    private static KeyValue kv(String key, String value) {
        return KeyValue.newBuilder()
                .setKey(key)
                .setValue(AnyValue.newBuilder().setStringValue(value))
                .build();
    }
}
