package com.example.otlp.grpc;

import com.example.otlp.util.MetricDataPointExtractor;
import io.grpc.stub.StreamObserver;
import io.opentelemetry.proto.collector.metrics.v1.ExportMetricsServiceRequest;
import io.opentelemetry.proto.collector.metrics.v1.ExportMetricsServiceResponse;
import io.opentelemetry.proto.collector.metrics.v1.MetricsServiceGrpc;
import net.devh.boot.grpc.server.service.GrpcService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@GrpcService
public class OtlpMetricsGrpcService extends MetricsServiceGrpc.MetricsServiceImplBase {

    private static final Logger log = LoggerFactory.getLogger(OtlpMetricsGrpcService.class);

    @Override
    public void export(ExportMetricsServiceRequest request,
                       StreamObserver<ExportMetricsServiceResponse> responseObserver) {
        try {
            var metrics = request.getResourceMetricsList().stream()
                    .flatMap(rm -> rm.getScopeMetricsList().stream())
                    .flatMap(sm -> sm.getMetricsList().stream())
                    .toList();
            log.debug("[gRPC/Metrics] 수신 metrics={}", metrics.size());

            metrics.forEach(metric ->
                    MetricDataPointExtractor.extract(metric).forEach(dp ->
                            log.info("[METRIC/{}] {} name={} value={}",
                                    dp.type(), dp.formattedTime(), dp.metricName(), dp.value())));

            responseObserver.onNext(ExportMetricsServiceResponse.getDefaultInstance());
            responseObserver.onCompleted();
        } catch (Exception e) {
            log.error("[gRPC/Metrics] 처리 중 오류", e);
            responseObserver.onError(e);
        }
    }
}
