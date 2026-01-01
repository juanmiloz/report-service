package co.com.bancolombia.model.report.error;

import co.com.bancolombia.model.shared.ErrorCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Getter
public enum ReportErrorCodes implements ErrorCode {

    REPORT_NOT_FOUND("RPT_001", 404, "Report not found with metric {0}");

    private final String appCode;
    private final int httpCode;
    private final String message;

}
