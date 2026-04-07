package com.example.otlp.grpc;

import com.example.otlp.processor.LogsProcessor;
import io.grpc.stub.StreamObserver;
import io.opentelemetry.proto.collector.logs.v1.ExportLogsServiceRequest;
import io.opentelemetry.proto.collector.logs.v1.ExportLogsServiceResponse;
import io.opentelemetry.proto.collector.logs.v1.LogsServiceGrpc;
import io.opentelemetry.proto.logs.v1.ScopeLogs;
import com.google.protobuf.util.JsonFormat;
import net.devh.boot.grpc.server.service.GrpcService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@GrpcService
public class OtlpLogsGrpcService extends LogsServiceGrpc.LogsServiceImplBase {

    private static final Logger log = LoggerFactory.getLogger(OtlpLogsGrpcService.class);

    private final LogsProcessor logsProcessor;

    public OtlpLogsGrpcService(LogsProcessor logsProcessor) {
        this.logsProcessor = logsProcessor;
    }

    @Override
    public void export(ExportLogsServiceRequest request,
                       StreamObserver<ExportLogsServiceResponse> responseObserver) {
        try {
            int recordCount = request.getResourceLogsList().stream()
                    .flatMap(r -> r.getScopeLogsList().stream())
                    .mapToInt(ScopeLogs::getLogRecordsCount)
                    .sum();
//            log.debug("[gRPC/Logs] 수신 logRecords={}", recordCount);
//
//            if (log.isDebugEnabled()) {
//                log.debug("[gRPC/Logs] raw=\n{}", JsonFormat.printer().includingDefaultValueFields().print(request));
//            }

            logsProcessor.process(request);

            responseObserver.onNext(ExportLogsServiceResponse.getDefaultInstance());
            responseObserver.onCompleted();
        } catch (Exception e) {
            log.error("[gRPC/Logs] 처리 중 오류", e);
            responseObserver.onError(e);
        }
    }
}
