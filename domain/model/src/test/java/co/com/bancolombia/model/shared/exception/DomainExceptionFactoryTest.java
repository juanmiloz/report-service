package co.com.bancolombia.model.shared.exception;

import co.com.bancolombia.model.shared.ErrorCode;
import co.com.bancolombia.model.shared.exception.error.AuthenticationErrorCode;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class DomainExceptionFactoryTest {

    private enum DummyCode implements ErrorCode {
        GREETING("DUM-001", 418, "Hello {0}, your number is {1}");

        private final String appCode;
        private final int httpCode;
        private final String message;

        DummyCode(String appCode, int httpCode, String message) {
            this.appCode = appCode;
            this.httpCode = httpCode;
            this.message = message;
        }

        @Override public String getAppCode() { return appCode; }
        @Override public int getHttpCode()   { return httpCode; }
        @Override public String getMessage() { return message; }
    }

    @Test
    void buildsExceptionWithFormattedMessage_whenPlaceholdersPresent() {
        DomainException ex = DomainExceptionFactory.exceptionOf(
                DummyCode.GREETING, "Juan", 7
        );

        assertEquals("Hello Juan, your number is 7", ex.getMessage());
        assertEquals("DUM-001", ex.getAppCode());
        assertEquals(418, ex.getHttpCode());
        assertEquals("Hello {0}, your number is {1}", ex.getMessageTemplate());
        assertSame(DummyCode.GREETING, ex.getErrorCode());
    }

    @Test
    void buildsExceptionWithRawMessage_whenNoPlaceholders() {
        DomainException ex = DomainExceptionFactory.exceptionOf(AuthenticationErrorCode.INVALID_TOKEN);

        assertEquals(AuthenticationErrorCode.INVALID_TOKEN.getMessage(), ex.getMessage());
        assertEquals(AuthenticationErrorCode.INVALID_TOKEN.getAppCode(), ex.getAppCode());
        assertEquals(AuthenticationErrorCode.INVALID_TOKEN.getHttpCode(), ex.getHttpCode());
        assertEquals(AuthenticationErrorCode.INVALID_TOKEN.getMessage(), ex.getMessageTemplate());
        assertSame(AuthenticationErrorCode.INVALID_TOKEN, ex.getErrorCode());
    }

}