package co.com.bancolombia.usecase.adjustMetric;

import co.com.bancolombia.model.report.ReportEntity;
import co.com.bancolombia.model.report.dto.request.ApprovedMetrics;
import co.com.bancolombia.model.report.gateways.ReportRepository;
import co.com.bancolombia.usecase.adjustMetric.contract.AdjustMetricUseCaseContract;
import co.com.bancolombia.usecase.adjustMetric.helper.BigDecimalHelper;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.util.function.Tuples;

import java.math.BigDecimal;
import java.util.Objects;

@RequiredArgsConstructor
public class AdjustMetricUseCase implements AdjustMetricUseCaseContract {

    private final ReportRepository reportRepository;

    @Override
    public Mono<Void> adjustMetric(ApprovedMetrics approvedMetrics) {
        return Flux.fromArray(ApprovedMetrics.class.getRecordComponents())
                .flatMap(component -> Mono.fromCallable(() -> component.getAccessor().invoke(approvedMetrics))
                        .filter(Objects::nonNull)
                        .map(raw -> Tuples.of(component.getName(), raw))
                ).filter(t -> t.getT2() != null)
                .flatMap(t -> {
                    String metric = t.getT1();
                    BigDecimal value = BigDecimalHelper.toBigDecimalSafe(t.getT2());
                    if (value.compareTo(BigDecimal.ZERO) == 0) return Mono.empty();

                    return reportRepository.findByMetric(metric)
                            .defaultIfEmpty(ReportEntity.builder()
                                    .metric(metric)
                                    .value("0")
                                    .build())
                            .map(current -> {
                                BigDecimal currentValue = BigDecimalHelper.toBigDecimalSafe(current.getValue());
                                BigDecimal updated = currentValue.add(value);
                                return current.toBuilder()
                                        .value(updated.toPlainString())
                                        .build();
                            })
                            .flatMap(reportRepository::upsertMetric);
                }).then();
    }

}
