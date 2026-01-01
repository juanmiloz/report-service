package co.com.bancolombia.model.shared.gateway;

import reactor.core.publisher.Mono;

public interface AuthGateway {

    Mono<String> currentUserId();

}
