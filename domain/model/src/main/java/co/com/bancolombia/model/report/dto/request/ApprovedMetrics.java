package co.com.bancolombia.model.report.dto.request;

import java.math.BigDecimal;

public record ApprovedMetrics(

        Long totalApprovedLoans,
        BigDecimal totalApprovedLoanAmount

) {
}
