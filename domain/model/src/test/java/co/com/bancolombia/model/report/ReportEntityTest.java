package co.com.bancolombia.model.report;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ReportEntityTest {

    @Test
    void builder_and_toBuilder_work() {
        ReportEntity e = ReportEntity.builder()
                .metric("totalApprovedLoans")
                .value("5")
                .build();

        assertEquals("totalApprovedLoans", e.getMetric());
        assertEquals("5", e.getValue());

        ReportEntity updated = e.toBuilder().value("7").build();
        assertEquals("totalApprovedLoans", updated.getMetric());
        assertEquals("7", updated.getValue());
        assertEquals("5", e.getValue()); // original unchanged
    }

    @Test
    void allArgsConstructor_and_setters_work() {
        ReportEntity e = new ReportEntity("totalApprovedLoanAmount", "123.45");
        assertEquals("totalApprovedLoanAmount", e.getMetric());
        assertEquals("123.45", e.getValue());

        e.setValue("200.00");
        assertEquals("200.00", e.getValue());
    }

}