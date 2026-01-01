package co.com.bancolombia.sqs.listener;

import co.com.bancolombia.sqs.listener.dto.ApprovedMetricsDTO;
import co.com.bancolombia.sqs.listener.mapper.ApprovedMetricsMapper;
import co.com.bancolombia.usecase.adjustMetric.contract.AdjustMetricUseCaseContract;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;
import software.amazon.awssdk.services.sqs.model.Message;

import java.util.function.Function;

@Service
@Slf4j
@RequiredArgsConstructor
public class SQSProcessor implements Function<Message, Mono<Void>> {

    private final AdjustMetricUseCaseContract useCase;
    private final ApprovedMetricsMapper approvedMetricsMapper;
    private final ObjectMapper mapper;

    @Override
    public Mono<Void> apply(Message message) {
        return Mono.fromCallable(() -> mapper.readValue(message.body(), ApprovedMetricsDTO.class))
                .subscribeOn(Schedulers.boundedElastic())
                .doOnNext(msg -> log.info("Entity received {}", msg))
                .map(approvedMetricsMapper::toApprovedMetrics)
                .doOnNext(entity -> log.info("SQS: entity {}", entity))
                .flatMap(useCase::adjustMetric)
                .doOnError(e -> log.error("SQS: error id={}", message.messageId(), e))
                .doFinally(sig -> log.info("SQS: done id={} sig={}", message.messageId(), sig))
                .then();
    }
}
