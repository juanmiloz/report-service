package co.com.bancolombia.usecase.adjustMetric.contract;

import co.com.bancolombia.model.report.dto.request.ApprovedMetrics;
import reactor.core.publisher.Mono;

public interface AdjustMetricUseCaseContract {

    Mono<Void> adjustMetric(ApprovedMetrics approvedMetrics);

}
