package co.com.bancolombia.api.api;

import org.springframework.web.reactive.function.server.ServerRequest;
import org.springframework.web.reactive.function.server.ServerResponse;
import reactor.core.publisher.Mono;

public interface ReportHandlerApi {

    Mono<ServerResponse> generateReport(ServerRequest request);

}
