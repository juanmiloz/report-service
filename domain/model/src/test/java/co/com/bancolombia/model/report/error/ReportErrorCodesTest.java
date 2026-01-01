package co.com.bancolombia.model.report.error;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ReportErrorCodesTest {

    @Test
    void fields_are_exposed_correctly() {
        ReportErrorCodes code = ReportErrorCodes.REPORT_NOT_FOUND;
        assertEquals("RPT_001", code.getAppCode());
        assertEquals(404, code.getHttpCode());
        assertEquals("Report not found with metric {0}", code.getMessage());
    }

}