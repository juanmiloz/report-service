package co.com.bancolombia.usecase.generatereport.contract;

import co.com.bancolombia.model.report.dto.response.ReportDTO;
import reactor.core.publisher.Mono;

public interface GenerateReportUseCaseContract {

    Mono<ReportDTO> generateReport();

}
