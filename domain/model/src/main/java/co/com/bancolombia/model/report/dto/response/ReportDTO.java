package co.com.bancolombia.model.report.dto.response;

import java.math.BigDecimal;

public record ReportDTO(
        Integer totalApprovedLoans,
        BigDecimal totalApprovedLoanAmount
) {

}
