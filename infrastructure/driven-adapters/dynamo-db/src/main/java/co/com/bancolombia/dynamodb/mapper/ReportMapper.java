package co.com.bancolombia.dynamodb.mapper;

import co.com.bancolombia.dynamodb.dao.ApprovedReport;
import co.com.bancolombia.model.report.ReportEntity;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ReportMapper {

    ApprovedReport toApprovedReport(ReportEntity reportEntity);

    ReportEntity toReportEntity(ApprovedReport approvedReport);

}
