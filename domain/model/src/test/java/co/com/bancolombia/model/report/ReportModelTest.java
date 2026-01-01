package co.com.bancolombia.model.report;

import co.com.bancolombia.model.report.error.ReportErrorCodes;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ReportModelTest {

    @Test
    void reportEntity_builder_y_toBuilder() {
        ReportEntity e = ReportEntity.builder()
                .metric("totalApprovedLoans")
                .value("5")
                .build();

        assertEquals("totalApprovedLoans", e.getMetric());
        assertEquals("5", e.getValue());

        ReportEntity updated = e.toBuilder().value("7").build();
        assertEquals("totalApprovedLoans", updated.getMetric());
        assertEquals("7", updated.getValue());

        assertEquals("5", e.getValue());
    }

    @Test
    void reportEntity_allArgsConstructor_y_setters() {
        ReportEntity e = new ReportEntity("totalApprovedLoanAmount", "123.45");
        assertEquals("totalApprovedLoanAmount", e.getMetric());
        assertEquals("123.45", e.getValue());

        e.setValue("200.00");
        assertEquals("200.00", e.getValue());
    }

    @Test
    void reportErrorCodes_campos_expuestos_correctamente() {
        ReportErrorCodes code = ReportErrorCodes.REPORT_NOT_FOUND;
        assertEquals("RPT_001", code.getAppCode());
        assertEquals(404, code.getHttpCode());
        assertEquals("Report not found with metric {0}", code.getMessage());
    }
}