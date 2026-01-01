package co.com.bancolombia.model.report.gateways;

import co.com.bancolombia.model.report.ReportEntity;
import reactor.core.publisher.Mono;

public interface ReportRepository {

    Mono<ReportEntity> findByMetric(String metric);
    Mono<ReportEntity> upsertMetric(ReportEntity reportEntity);

}
