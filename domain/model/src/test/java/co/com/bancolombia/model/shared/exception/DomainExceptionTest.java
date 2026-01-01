package co.com.bancolombia.model.shared.exception;

import co.com.bancolombia.model.shared.ErrorCode;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DomainExceptionTest {

    private enum SimpleCode implements ErrorCode {
        SIMPLE("APP-XYZ", 400, "Something happened");

        private final String appCode;
        private final int httpCode;
        private final String message;

        SimpleCode(String appCode, int httpCode, String message) {
            this.appCode = appCode;
            this.httpCode = httpCode;
            this.message = message;
        }

        @Override public String getAppCode() { return appCode; }
        @Override public int getHttpCode()   { return httpCode; }
        @Override public String getMessage() { return message; }
    }

    @Test
    void storesErrorCodeAndDetail_andDelegatesGetters() {
        DomainException ex = new DomainException(SimpleCode.SIMPLE, "Detailed message");

        assertEquals("Detailed message", ex.getMessage());
        assertSame(SimpleCode.SIMPLE, ex.getErrorCode());
        assertEquals("APP-XYZ", ex.getAppCode());
        assertEquals(400, ex.getHttpCode());
        assertEquals("Something happened", ex.getMessageTemplate());
        assertNull(ex.getCause());
    }

}