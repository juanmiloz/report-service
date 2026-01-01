package co.com.bancolombia.sqs.listener.mapper;

import co.com.bancolombia.model.report.dto.request.ApprovedMetrics;
import co.com.bancolombia.sqs.listener.dto.ApprovedMetricsDTO;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ApprovedMetricsMapper {

    @Mapping(source = "additionalLoanApproved", target = "totalApprovedLoans")
    @Mapping(source = "additionalAmountApproved", target = "totalApprovedLoanAmount")
    ApprovedMetrics toApprovedMetrics(ApprovedMetricsDTO approvedMetricsDTO);

}
