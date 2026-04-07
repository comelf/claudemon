package com.example.otlp.util;

import io.opentelemetry.proto.metrics.v1.Metric;
import io.opentelemetry.proto.metrics.v1.NumberDataPoint;

import java.time.Instant;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.List;

public final class MetricDataPointExtractor {

    private static final DateTimeFormatter TIME_FMT =
            DateTimeFormatter.ofPattern("HH:mm:ss").withZone(ZoneId.systemDefault());

    private MetricDataPointExtractor() {
    }

    public record DataPoint(String metricName, String type, double value, Instant timestamp) {
        public String formattedTime() {
            return TIME_FMT.format(timestamp);
        }
    }

    public static List<DataPoint> extract(Metric metric) {
        return switch (metric.getDataCase()) {
            case GAUGE -> metric.getGauge().getDataPointsList().stream()
                    .map(dp -> toDataPoint(metric.getName(), "gauge", dp))
                    .toList();
            case SUM -> metric.getSum().getDataPointsList().stream()
                    .map(dp -> toDataPoint(metric.getName(), "sum", dp))
                    .toList();
            case HISTOGRAM -> metric.getHistogram().getDataPointsList().stream()
                    .map(dp -> new DataPoint(
                            metric.getName(), "histogram",
                            dp.hasSum() ? dp.getSum() : dp.getCount(),
                            toInstant(dp.getTimeUnixNano())))
                    .toList();
            default -> List.of();
        };
    }

    private static DataPoint toDataPoint(String name, String type, NumberDataPoint dp) {
        double value = switch (dp.getValueCase()) {
            case AS_DOUBLE -> dp.getAsDouble();
            case AS_INT -> (double) dp.getAsInt();
            default -> 0.0;
        };
        return new DataPoint(name, type, value, toInstant(dp.getTimeUnixNano()));
    }

    private static Instant toInstant(long nanos) {
        return nanos > 0
                ? Instant.ofEpochSecond(nanos / 1_000_000_000L, nanos % 1_000_000_000L)
                : Instant.now();
    }
}