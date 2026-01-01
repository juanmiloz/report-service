package co.com.bancolombia.usecase.generatereport;

import co.com.bancolombia.model.report.ReportEntity;
import co.com.bancolombia.model.report.dto.response.ReportDTO;
import co.com.bancolombia.model.report.gateways.ReportRepository;
import co.com.bancolombia.usecase.generatereport.contract.GenerateReportUseCaseContract;
import lombok.RequiredArgsConstructor;
import reactor.core.publisher.Mono;

import java.math.BigDecimal;

@RequiredArgsConstructor
public class GenerateReportUseCase implements GenerateReportUseCaseContract {

    private static final String M_TOTAL_LOANS = "totalApprovedLoans";
    private static final String M_TOTAL_AMOUNT = "totalApprovedLoanAmount";

    private final ReportRepository reportRepository;


    @Override
    public Mono<ReportDTO> generateReport() {
        Mono<Integer> totalLoans = reportRepository.findByMetric(M_TOTAL_LOANS)
                .map(ReportEntity::getValue)
                .map(Integer::valueOf)
                .defaultIfEmpty(0);

        Mono<BigDecimal> totalAmount = reportRepository.findByMetric(M_TOTAL_AMOUNT)
                .map(ReportEntity::getValue)
                .map(BigDecimal::new)
                .defaultIfEmpty(BigDecimal.ZERO);

        return Mono.zip(totalLoans, totalAmount)
                .map(tuple -> new ReportDTO(tuple.getT1(), tuple.getT2()));
    }
}
