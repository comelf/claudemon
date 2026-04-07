package com.example.otlp.grpc;

import io.grpc.stub.StreamObserver;
import io.opentelemetry.proto.collector.trace.v1.ExportTraceServiceRequest;
import io.opentelemetry.proto.collector.trace.v1.ExportTraceServiceResponse;
import io.opentelemetry.proto.collector.trace.v1.TraceServiceGrpc;
import io.opentelemetry.proto.trace.v1.ScopeSpans;
import net.devh.boot.grpc.server.service.GrpcService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@GrpcService
public class OtlpTracesGrpcService extends TraceServiceGrpc.TraceServiceImplBase {

    private static final Logger log = LoggerFactory.getLogger(OtlpTracesGrpcService.class);

    @Override
    public void export(ExportTraceServiceRequest request,
                       StreamObserver<ExportTraceServiceResponse> responseObserver) {
        try {
            int spanCount = request.getResourceSpansList().stream()
                    .flatMap(r -> r.getScopeSpansList().stream())
                    .mapToInt(ScopeSpans::getSpansCount)
                    .sum();
            log.debug("[gRPC/Traces] 수신 spans={} (트레이스 처리는 미구현)", spanCount);

            responseObserver.onNext(ExportTraceServiceResponse.getDefaultInstance());
            responseObserver.onCompleted();
        } catch (Exception e) {
            log.error("[gRPC/Traces] 처리 중 오류", e);
            responseObserver.onError(e);
        }
    }
}
