package co.com.bancolombia.model.shared.exception.error;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class AuthenticationErrorCodeTest {

    @Test
    void invalidToken_hasExpectedFields() {
        AuthenticationErrorCode c = AuthenticationErrorCode.INVALID_TOKEN;
        assertEquals("AUTH-001", c.getAppCode());
        assertEquals(401, c.getHttpCode());
        assertEquals("Invalid JWT token", c.getMessage());
    }

    @Test
    void expiredToken_hasExpectedFields() {
        AuthenticationErrorCode c = AuthenticationErrorCode.EXPIRED_TOKEN;
        assertEquals("AUTH-002", c.getAppCode());
        assertEquals(401, c.getHttpCode());
        assertEquals("Expired JWT token", c.getMessage());
    }

}