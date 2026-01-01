package co.com.bancolombia.sqs.listener.dto;

import java.math.BigDecimal;

public record ApprovedMetricsDTO(
        Integer additionalLoanApproved,
        BigDecimal additionalAmountApproved
) {
}
