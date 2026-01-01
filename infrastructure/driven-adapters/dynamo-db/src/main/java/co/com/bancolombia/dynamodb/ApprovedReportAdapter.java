package co.com.bancolombia.dynamodb;

import co.com.bancolombia.dynamodb.dao.ApprovedReport;
import co.com.bancolombia.dynamodb.mapper.ReportMapper;
import co.com.bancolombia.model.report.ReportEntity;
import co.com.bancolombia.model.report.gateways.ReportRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import reactor.core.publisher.Mono;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbAsyncTable;
import software.amazon.awssdk.enhanced.dynamodb.DynamoDbEnhancedAsyncClient;
import software.amazon.awssdk.enhanced.dynamodb.TableSchema;

import java.util.Optional;

@Repository
@RequiredArgsConstructor
public class ApprovedReportAdapter implements ReportRepository {

    private static final String TABLE_NAME = "approved_reports";

    private final DynamoDbEnhancedAsyncClient enhancedClient;
    private final ReportMapper reportMapper;

    private DynamoDbAsyncTable<ApprovedReport> table() {
        return enhancedClient.table(TABLE_NAME, TableSchema.fromBean(ApprovedReport.class));
    }

    @Override
    public Mono<ReportEntity> findByMetric(String metric) {
        return Mono.fromFuture(table()
                .getItem(r -> r.key(k -> k.partitionValue(metric)))
                .thenApply(Optional::ofNullable)
        ).flatMap(opt -> opt
                .map(approvedReport -> Mono.just(reportMapper.toReportEntity(approvedReport)))
                .orElseGet(Mono::empty)
        );
    }

    @Override
    public Mono<ReportEntity> upsertMetric(ReportEntity reportEntity) {
        return Mono.fromFuture(table()
                .putItem(reportMapper.toApprovedReport(reportEntity))
                .thenApply(v -> reportEntity)
        );
    }

}
