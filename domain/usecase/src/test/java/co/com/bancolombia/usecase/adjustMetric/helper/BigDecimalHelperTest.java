package co.com.bancolombia.usecase.adjustMetric.helper;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

class BigDecimalHelperTest {

    private static void assertBigDecimalEquals(String expected, BigDecimal actual) {
        assertNotNull(actual);
        assertEquals(0, actual.compareTo(new BigDecimal(expected)),
                () -> "Expected " + expected + " but was " + actual.toPlainString());
    }

    @Nested
    class ToBigDecimalSafe_String {

        @Test
        void shouldReturnZeroWhenNull() {
            assertBigDecimalEquals("0", BigDecimalHelper.toBigDecimalSafe((String) null));
        }

        @Test
        void shouldReturnZeroWhenEmptyOrBlank() {
            assertBigDecimalEquals("0", BigDecimalHelper.toBigDecimalSafe(""));
            assertBigDecimalEquals("0", BigDecimalHelper.toBigDecimalSafe("   "));
        }

        @Test
        void shouldParseIntegerAndDecimal() {
            assertBigDecimalEquals("123", BigDecimalHelper.toBigDecimalSafe("123"));
            assertBigDecimalEquals("123.45", BigDecimalHelper.toBigDecimalSafe("123.45"));
        }

        @Test
        void shouldTrimSpaces() {
            assertBigDecimalEquals("77", BigDecimalHelper.toBigDecimalSafe("   77   "));
        }

        @Test
        void shouldSupportSignsAndNegatives() {
            assertBigDecimalEquals("-10", BigDecimalHelper.toBigDecimalSafe("-10"));
            assertBigDecimalEquals("10", BigDecimalHelper.toBigDecimalSafe("+10"));
        }

        @Test
        void shouldSupportScientificNotation() {
            assertEquals(0, BigDecimalHelper.toBigDecimalSafe("1E+3").compareTo(new BigDecimal("1000")));
        }

        @Test
        void shouldReturnZeroForInvalidStrings() {
            assertBigDecimalEquals("0", BigDecimalHelper.toBigDecimalSafe("abc"));
            assertBigDecimalEquals("0", BigDecimalHelper.toBigDecimalSafe("12,34"));
        }
    }

    @Nested
    class ToBigDecimalSafe_String_WithFallback {

        @Test
        void shouldReturnFallbackWhenNullOrBlank() {
            assertBigDecimalEquals("9.99", BigDecimalHelper.toBigDecimalSafe((String) null, new BigDecimal("9.99")));
            assertBigDecimalEquals("9.99", BigDecimalHelper.toBigDecimalSafe("", new BigDecimal("9.99")));
            assertBigDecimalEquals("9.99", BigDecimalHelper.toBigDecimalSafe("   ", new BigDecimal("9.99")));
        }

        @Test
        void shouldReturnFallbackWhenInvalid() {
            assertBigDecimalEquals("42", BigDecimalHelper.toBigDecimalSafe("xx", new BigDecimal("42")));
        }

        @Test
        void shouldIgnoreFallbackWhenValid() {
            assertBigDecimalEquals("7", BigDecimalHelper.toBigDecimalSafe("7", new BigDecimal("42")));
        }
    }

    @Nested
    class ToBigDecimalSafe_Object {

        @Test
        void shouldReturnZeroWhenNull() {
            assertBigDecimalEquals("0", BigDecimalHelper.toBigDecimalSafe((Object) null));
        }

        @Test
        void shouldReturnSameWhenBigDecimal() {
            BigDecimal bd = new BigDecimal("123.456");
            assertSame(bd, BigDecimalHelper.toBigDecimalSafe(bd));
        }

        @Test
        void shouldConvertFromIntegerAndLong() {
            assertBigDecimalEquals("15", BigDecimalHelper.toBigDecimalSafe(Integer.valueOf(15)));
            assertBigDecimalEquals("10000000000", BigDecimalHelper.toBigDecimalSafe(Long.valueOf(10_000_000_000L)));
        }

        @Test
        void shouldConvertFromDoubleUsingToString() {
            assertBigDecimalEquals("0.1", BigDecimalHelper.toBigDecimalSafe(Double.valueOf(0.1)));
        }

        @Test
        void shouldConvertFromValidString() {
            assertBigDecimalEquals("33.3", BigDecimalHelper.toBigDecimalSafe((Object) "33.3"));
        }

        @Test
        void shouldConvertFromObjectWithValidToString() {
            Object o = new Object() {
                @Override
                public String toString() {
                    return "250.75";
                }
            };
            assertBigDecimalEquals("250.75", BigDecimalHelper.toBigDecimalSafe(o));
        }

        @Test
        void shouldReturnZeroFromObjectWithInvalidToString() {
            Object o = new Object() {
                @Override
                public String toString() {
                    return "no-num";
                }
            };
            assertBigDecimalEquals("0", BigDecimalHelper.toBigDecimalSafe(o));
        }
    }

    @Nested
    class ToBigDecimalSafe_Object_WithFallback {

        @Test
        void shouldReturnFallbackWhenNull() {
            assertBigDecimalEquals("5", BigDecimalHelper.toBigDecimalSafe(null, new BigDecimal("5")));
        }

        @Test
        void shouldReturnSameWhenBigDecimal() {
            BigDecimal bd = new BigDecimal("7");
            assertSame(bd, BigDecimalHelper.toBigDecimalSafe(bd, new BigDecimal("999")));
        }

        @Test
        void shouldReturnNumberIgnoringFallback() {
            assertBigDecimalEquals("123", BigDecimalHelper.toBigDecimalSafe(Integer.valueOf(123), new BigDecimal("999")));
        }

        @Test
        void shouldReturnValidStringIgnoringFallback() {
            assertBigDecimalEquals("88.01", BigDecimalHelper.toBigDecimalSafe((Object) "88.01", new BigDecimal("999")));
        }

        @Test
        void shouldReturnFallbackWhenInvalidString() {
            assertBigDecimalEquals("999", BigDecimalHelper.toBigDecimalSafe((Object) "abc", new BigDecimal("999")));
        }

        @Test
        void shouldReturnFallbackWhenObjectHasInvalidToString() {
            Object o = new Object() { @Override public String toString() { return "x-y-z"; } };
            assertBigDecimalEquals("42", BigDecimalHelper.toBigDecimalSafe(o, new BigDecimal("42")));
        }
    }
}