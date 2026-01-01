package co.com.bancolombia.usecase.generatereport;

import co.com.bancolombia.model.report.ReportEntity;
import co.com.bancolombia.model.report.dto.response.ReportDTO;
import co.com.bancolombia.model.report.gateways.ReportRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.math.BigDecimal;

import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;


@ExtendWith(MockitoExtension.class)
class GenerateReportUseCaseTest {

    private static final String METRIC_TOTAL_LOANS = "totalApprovedLoans";
    private static final String METRIC_TOTAL_AMOUNT = "totalApprovedLoanAmount";

    @Mock
    private ReportRepository reportRepository;

    private GenerateReportUseCase useCase;

    @BeforeEach
    void setUp() {
        useCase = new GenerateReportUseCase(reportRepository);
    }

    private ReportEntity entity(String metric, String value) {
        return ReportEntity.builder().metric(metric).value(value).build();
    }

    @Test
    void shouldReturnBothMetricsWhenPresent() {
        when(reportRepository.findByMetric(eq(METRIC_TOTAL_LOANS)))
                .thenReturn(Mono.just(entity(METRIC_TOTAL_LOANS, "7")));
        when(reportRepository.findByMetric(eq(METRIC_TOTAL_AMOUNT)))
                .thenReturn(Mono.just(entity(METRIC_TOTAL_AMOUNT, "12345.67")));

        StepVerifier.create(useCase.generateReport())
                .expectNext(new ReportDTO(7, new BigDecimal("12345.67")))
                .verifyComplete();
    }

    @Test
    void shouldDefaultLoansToZeroWhenMissing() {
        when(reportRepository.findByMetric(eq(METRIC_TOTAL_LOANS)))
                .thenReturn(Mono.empty());
        when(reportRepository.findByMetric(eq(METRIC_TOTAL_AMOUNT)))
                .thenReturn(Mono.just(entity(METRIC_TOTAL_AMOUNT, "999.99")));

        StepVerifier.create(useCase.generateReport())
                .expectNext(new ReportDTO(0, new BigDecimal("999.99")))
                .verifyComplete();
    }

    @Test
    void shouldDefaultAmountToZeroWhenMissing() {
        when(reportRepository.findByMetric(eq(METRIC_TOTAL_LOANS)))
                .thenReturn(Mono.just(entity(METRIC_TOTAL_LOANS, "12")));
        when(reportRepository.findByMetric(eq(METRIC_TOTAL_AMOUNT)))
                .thenReturn(Mono.empty());

        StepVerifier.create(useCase.generateReport())
                .expectNext(new ReportDTO(12, BigDecimal.ZERO))
                .verifyComplete();
    }

    @Test
    void shouldReturnZerosWhenBothMissing() {
        when(reportRepository.findByMetric(eq(METRIC_TOTAL_LOANS)))
                .thenReturn(Mono.empty());
        when(reportRepository.findByMetric(eq(METRIC_TOTAL_AMOUNT)))
                .thenReturn(Mono.empty());

        StepVerifier.create(useCase.generateReport())
                .expectNext(new ReportDTO(0, BigDecimal.ZERO))
                .verifyComplete();
    }

    @Test
    void shouldPropagateErrorIfRepositoryFails() {
        when(reportRepository.findByMetric(eq(METRIC_TOTAL_LOANS)))
                .thenReturn(Mono.error(new RuntimeException("DB down")));
        when(reportRepository.findByMetric(eq(METRIC_TOTAL_AMOUNT)))
                .thenReturn(Mono.just(entity(METRIC_TOTAL_AMOUNT, "1.00")));

        StepVerifier.create(useCase.generateReport())
                .expectErrorMatches(ex -> ex instanceof RuntimeException
                        && "DB down".equals(ex.getMessage()))
                .verify();
    }
}
