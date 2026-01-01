package co.com.bancolombia.api;

import co.com.bancolombia.api.api.ReportHandlerApi;
import co.com.bancolombia.usecase.generatereport.contract.GenerateReportUseCaseContract;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

@Component
@RequiredArgsConstructor
public class ReportHandler implements ReportHandlerApi {

    private final GenerateReportUseCaseContract generateReportUseCaseContract;

    @Override
    @PreAuthorize("hasAuthority('ADMIN')")
    public Mono<ServerResponse> generateReport(ServerRequest request) {
        return generateReportUseCaseContract.generateReport()
                .flatMap(res -> ServerResponse.ok().bodyValue(res));
    }
}
