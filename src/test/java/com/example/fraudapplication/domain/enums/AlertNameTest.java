package com.example.fraudapplication.domain.enums;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("AlertName Enum Tests")
class AlertNameTest {

    @Test
    @DisplayName("Test all enum values exist")
    void testAllEnumValuesExist() {
        // When & Then
        AlertName[] values = AlertName.values();
        assertEquals(3, values.length);
        assertEquals(AlertName.HIGH_TRANSACTION, values[0]);
        assertEquals(AlertName.MULTIPLE_SERVICE, values[1]);
        assertEquals(AlertName.PING_PONG, values[2]);
    }

    @Test
    @DisplayName("Test HIGH_TRANSACTION enum value")
    void testHighTransactionEnumValue() {
        // When
        AlertName alertName = AlertName.HIGH_TRANSACTION;

        // Then
        assertNotNull(alertName);
        assertEquals("High Transaction Alert", alertName.getAlertName());
        assertEquals("Transaction amount is 5x above the user's average in the last 24 hours", alertName.getAlertMessage());
    }

    @Test
    @DisplayName("Test MULTIPLE_SERVICE enum value")
    void testMultipleServiceEnumValue() {
        // When
        AlertName alertName = AlertName.MULTIPLE_SERVICE;

        // Then
        assertNotNull(alertName);
        assertEquals("Multiple Service Alert", alertName.getAlertName());
        assertEquals("User conducting transaction in more than 3 distinct services within 5-minute window ", alertName.getAlertMessage());
    }

    @Test
    @DisplayName("Test PING_PONG enum value")
    void testPingPongEnumValue() {
        // When
        AlertName alertName = AlertName.PING_PONG;

        // Then
        assertNotNull(alertName);
        assertEquals("Ping-Pong Activity Alert", alertName.getAlertName());
        assertEquals("User's transactions bouncing back and forth between two services within 10-minute window", alertName.getAlertMessage());
    }

    @Test
    @DisplayName("Test getAlertName() for HIGH_TRANSACTION")
    void testGetAlertNameForHighTransaction() {
        // When
        String alertName = AlertName.HIGH_TRANSACTION.getAlertName();

        // Then
        assertEquals("High Transaction Alert", alertName);
    }

    @Test
    @DisplayName("Test getAlertName() for MULTIPLE_SERVICE")
    void testGetAlertNameForMultipleService() {
        // When
        String alertName = AlertName.MULTIPLE_SERVICE.getAlertName();

        // Then
        assertEquals("Multiple Service Alert", alertName);
    }

    @Test
    @DisplayName("Test getAlertName() for PING_PONG")
    void testGetAlertNameForPingPong() {
        // When
        String alertName = AlertName.PING_PONG.getAlertName();

        // Then
        assertEquals("Ping-Pong Activity Alert", alertName);
    }

    @Test
    @DisplayName("Test getAlertMessage() for HIGH_TRANSACTION")
    void testGetAlertMessageForHighTransaction() {
        // When
        String alertMessage = AlertName.HIGH_TRANSACTION.getAlertMessage();

        // Then
        assertEquals("Transaction amount is 5x above the user's average in the last 24 hours", alertMessage);
    }

    @Test
    @DisplayName("Test getAlertMessage() for MULTIPLE_SERVICE")
    void testGetAlertMessageForMultipleService() {
        // When
        String alertMessage = AlertName.MULTIPLE_SERVICE.getAlertMessage();

        // Then
        assertEquals("User conducting transaction in more than 3 distinct services within 5-minute window ", alertMessage);
    }

    @Test
    @DisplayName("Test getAlertMessage() for PING_PONG")
    void testGetAlertMessageForPingPong() {
        // When
        String alertMessage = AlertName.PING_PONG.getAlertMessage();

        // Then
        assertEquals("User's transactions bouncing back and forth between two services within 10-minute window", alertMessage);
    }

    @Test
    @DisplayName("Test verify alert messages match expected values")
    void testVerifyAlertMessagesMatchExpectedValues() {
        // Given
        String expectedHighTransactionMessage = "Transaction amount is 5x above the user's average in the last 24 hours";
        String expectedMultipleServiceMessage = "User conducting transaction in more than 3 distinct services within 5-minute window ";
        String expectedPingPongMessage = "User's transactions bouncing back and forth between two services within 10-minute window";

        // When & Then
        assertEquals(expectedHighTransactionMessage, AlertName.HIGH_TRANSACTION.getAlertMessage());
        assertEquals(expectedMultipleServiceMessage, AlertName.MULTIPLE_SERVICE.getAlertMessage());
        assertEquals(expectedPingPongMessage, AlertName.PING_PONG.getAlertMessage());
    }

    @Test
    @DisplayName("Test verify alert names match expected values")
    void testVerifyAlertNamesMatchExpectedValues() {
        // Given
        String expectedHighTransactionName = "High Transaction Alert";
        String expectedMultipleServiceName = "Multiple Service Alert";
        String expectedPingPongName = "Ping-Pong Activity Alert";

        // When & Then
        assertEquals(expectedHighTransactionName, AlertName.HIGH_TRANSACTION.getAlertName());
        assertEquals(expectedMultipleServiceName, AlertName.MULTIPLE_SERVICE.getAlertName());
        assertEquals(expectedPingPongName, AlertName.PING_PONG.getAlertName());
    }

    @Test
    @DisplayName("Test valueOf with valid name")
    void testValueOfValidName() {
        // When & Then
        assertEquals(AlertName.HIGH_TRANSACTION, AlertName.valueOf("HIGH_TRANSACTION"));
        assertEquals(AlertName.MULTIPLE_SERVICE, AlertName.valueOf("MULTIPLE_SERVICE"));
        assertEquals(AlertName.PING_PONG, AlertName.valueOf("PING_PONG"));
    }

    @Test
    @DisplayName("Test valueOf with invalid name throws exception")
    void testValueOfInvalidNameThrowsException() {
        // When & Then
        assertThrows(IllegalArgumentException.class, () -> AlertName.valueOf("INVALID_ALERT"));
        assertThrows(IllegalArgumentException.class, () -> AlertName.valueOf("high_transaction"));
        assertThrows(IllegalArgumentException.class, () -> AlertName.valueOf(""));
        assertThrows(IllegalArgumentException.class, () -> AlertName.valueOf(null));
    }

    @Test
    @DisplayName("Test enum values are distinct")
    void testEnumValuesAreDistinct() {
        // When & Then
        assertNotEquals(AlertName.HIGH_TRANSACTION, AlertName.MULTIPLE_SERVICE);
        assertNotEquals(AlertName.HIGH_TRANSACTION, AlertName.PING_PONG);
        assertNotEquals(AlertName.MULTIPLE_SERVICE, AlertName.PING_PONG);
    }

    @Test
    @DisplayName("Test enum values are not null")
    void testEnumValuesAreNotNull() {
        // When & Then
        assertNotNull(AlertName.HIGH_TRANSACTION);
        assertNotNull(AlertName.MULTIPLE_SERVICE);
        assertNotNull(AlertName.PING_PONG);
    }

    @Test
    @DisplayName("Test enum ordinal values")
    void testEnumOrdinalValues() {
        // When & Then
        assertEquals(0, AlertName.HIGH_TRANSACTION.ordinal());
        assertEquals(1, AlertName.MULTIPLE_SERVICE.ordinal());
        assertEquals(2, AlertName.PING_PONG.ordinal());
    }

    @Test
    @DisplayName("Test enum name method")
    void testEnumNameMethod() {
        // When & Then
        assertEquals("HIGH_TRANSACTION", AlertName.HIGH_TRANSACTION.name());
        assertEquals("MULTIPLE_SERVICE", AlertName.MULTIPLE_SERVICE.name());
        assertEquals("PING_PONG", AlertName.PING_PONG.name());
    }

    @Test
    @DisplayName("Test getAlertName returns non-null for all values")
    void testGetAlertNameReturnsNonNullForAllValues() {
        // When & Then
        assertNotNull(AlertName.HIGH_TRANSACTION.getAlertName());
        assertNotNull(AlertName.MULTIPLE_SERVICE.getAlertName());
        assertNotNull(AlertName.PING_PONG.getAlertName());
    }

    @Test
    @DisplayName("Test getAlertMessage returns non-null for all values")
    void testGetAlertMessageReturnsNonNullForAllValues() {
        // When & Then
        assertNotNull(AlertName.HIGH_TRANSACTION.getAlertMessage());
        assertNotNull(AlertName.MULTIPLE_SERVICE.getAlertMessage());
        assertNotNull(AlertName.PING_PONG.getAlertMessage());
    }

    @Test
    @DisplayName("Test getAlertName returns non-empty string for all values")
    void testGetAlertNameReturnsNonEmptyStringForAllValues() {
        // When & Then
        assertFalse(AlertName.HIGH_TRANSACTION.getAlertName().isEmpty());
        assertFalse(AlertName.MULTIPLE_SERVICE.getAlertName().isEmpty());
        assertFalse(AlertName.PING_PONG.getAlertName().isEmpty());
    }

    @Test
    @DisplayName("Test getAlertMessage returns non-empty string for all values")
    void testGetAlertMessageReturnsNonEmptyStringForAllValues() {
        // When & Then
        assertFalse(AlertName.HIGH_TRANSACTION.getAlertMessage().isEmpty());
        assertFalse(AlertName.MULTIPLE_SERVICE.getAlertMessage().isEmpty());
        assertFalse(AlertName.PING_PONG.getAlertMessage().isEmpty());
    }

    @Test
    @DisplayName("Test enum comparison using compareTo")
    void testEnumComparisonUsingCompareTo() {
        // When & Then
        assertTrue(AlertName.HIGH_TRANSACTION.compareTo(AlertName.MULTIPLE_SERVICE) < 0);
        assertTrue(AlertName.MULTIPLE_SERVICE.compareTo(AlertName.PING_PONG) < 0);
        assertTrue(AlertName.HIGH_TRANSACTION.compareTo(AlertName.PING_PONG) < 0);
        assertEquals(0, AlertName.HIGH_TRANSACTION.compareTo(AlertName.HIGH_TRANSACTION));
        assertEquals(0, AlertName.MULTIPLE_SERVICE.compareTo(AlertName.MULTIPLE_SERVICE));
        assertEquals(0, AlertName.PING_PONG.compareTo(AlertName.PING_PONG));
    }

    @Test
    @DisplayName("Test enum in switch statement")
    void testEnumInSwitchStatement() {
        // Given
        AlertName[] alertNames = {AlertName.HIGH_TRANSACTION, AlertName.MULTIPLE_SERVICE, AlertName.PING_PONG};

        // When & Then
        for (AlertName alertName : alertNames) {
            String result = switch (alertName) {
                case HIGH_TRANSACTION -> "HIGH";
                case MULTIPLE_SERVICE -> "MULTIPLE";
                case PING_PONG -> "PING";
            };
            assertNotNull(result);
        }
    }

    @Test
    @DisplayName("Test enum values array contains all values")
    void testEnumValuesArrayContainsAllValues() {
        // When
        AlertName[] values = AlertName.values();

        // Then
        assertTrue(java.util.Arrays.asList(values).contains(AlertName.HIGH_TRANSACTION));
        assertTrue(java.util.Arrays.asList(values).contains(AlertName.MULTIPLE_SERVICE));
        assertTrue(java.util.Arrays.asList(values).contains(AlertName.PING_PONG));
    }

    @Test
    @DisplayName("Test enum alert names contain expected keywords")
    void testEnumAlertNamesContainExpectedKeywords() {
        // When & Then
        assertTrue(AlertName.HIGH_TRANSACTION.getAlertName().contains("High"));
        assertTrue(AlertName.HIGH_TRANSACTION.getAlertName().contains("Transaction"));
        assertTrue(AlertName.MULTIPLE_SERVICE.getAlertName().contains("Multiple"));
        assertTrue(AlertName.MULTIPLE_SERVICE.getAlertName().contains("Service"));
        assertTrue(AlertName.PING_PONG.getAlertName().contains("Ping-Pong"));
        assertTrue(AlertName.PING_PONG.getAlertName().contains("Activity"));
    }

    @Test
    @DisplayName("Test enum alert messages contain expected keywords")
    void testEnumAlertMessagesContainExpectedKeywords() {
        // When & Then
        assertTrue(AlertName.HIGH_TRANSACTION.getAlertMessage().contains("5x"));
        assertTrue(AlertName.HIGH_TRANSACTION.getAlertMessage().contains("average"));
        assertTrue(AlertName.MULTIPLE_SERVICE.getAlertMessage().contains("3 distinct services"));
        assertTrue(AlertName.MULTIPLE_SERVICE.getAlertMessage().contains("5-minute"));
        assertTrue(AlertName.PING_PONG.getAlertMessage().contains("bouncing back and forth"));
        assertTrue(AlertName.PING_PONG.getAlertMessage().contains("10-minute"));
    }

    @Test
    @DisplayName("Test enum is final (cannot be extended)")
    void testEnumIsFinal() {
        // When & Then
        assertTrue(AlertName.class.isEnum());
        assertTrue(java.lang.reflect.Modifier.isFinal(AlertName.class.getModifiers()));
    }

    @Test
    @DisplayName("Test enum has private constructor")
    void testEnumHasPrivateConstructor() throws NoSuchMethodException {
        // When & Then
        java.lang.reflect.Constructor<?>[] constructors = AlertName.class.getDeclaredConstructors();
        assertTrue(constructors.length > 0);
        for (java.lang.reflect.Constructor<?> constructor : constructors) {
            assertTrue(java.lang.reflect.Modifier.isPrivate(constructor.getModifiers()));
        }
    }
}