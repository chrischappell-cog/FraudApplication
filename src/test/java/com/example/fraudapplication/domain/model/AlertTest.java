package com.example.fraudapplication.domain.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Alert Model Tests")
class AlertTest {

    @Test
    @DisplayName("Test builder pattern with all fields")
    void testBuilderPatternWithAllFields() {
        // Given
        String userId = "user123";
        String alertName = "High Transaction Alert";
        String alertMessage = "Transaction amount is 5x above the user's average in the last 24 hours";
        String alertTime = "2024-04-23 10:30:45 AM";

        // When
        Alert alert = Alert.builder()
                .userId(userId)
                .alertName(alertName)
                .alertMessage(alertMessage)
                .alertTime(alertTime)
                .build();

        // Then
        assertNotNull(alert);
        assertEquals(userId, alert.getUserId());
        assertEquals(alertName, alert.getAlertName());
        assertEquals(alertMessage, alert.getAlertMessage());
        assertEquals(alertTime, alert.getAlertTime());
    }

    @Test
    @DisplayName("Test builder pattern with partial fields")
    void testBuilderPatternWithPartialFields() {
        // When
        Alert alert = Alert.builder()
                .userId("user456")
                .alertName("Test Alert")
                .build();

        // Then
        assertNotNull(alert);
        assertEquals("user456", alert.getUserId());
        assertEquals("Test Alert", alert.getAlertName());
        assertNull(alert.getAlertMessage());
        assertNull(alert.getAlertTime());
    }

    @Test
    @DisplayName("Test no-args constructor")
    void testNoArgsConstructor() {
        // When
        Alert alert = new Alert();

        // Then
        assertNotNull(alert);
        assertNull(alert.getUserId());
        assertNull(alert.getAlertName());
        assertNull(alert.getAlertMessage());
        assertNull(alert.getAlertTime());
    }

    @Test
    @DisplayName("Test all-args constructor")
    void testAllArgsConstructor() {
        // Given
        String userId = "user789";
        String alertName = "Multiple Service Alert";
        String alertMessage = "User conducting transaction in more than 3 distinct services within 5-minute window";
        String alertTime = "2024-04-23 2:15:30 PM";

        // When
        Alert alert = new Alert(userId, alertName, alertMessage, alertTime);

        // Then
        assertNotNull(alert);
        assertEquals(userId, alert.getUserId());
        assertEquals(alertName, alert.getAlertName());
        assertEquals(alertMessage, alert.getAlertMessage());
        assertEquals(alertTime, alert.getAlertTime());
    }

    @Test
    @DisplayName("Test setters")
    void testSetters() {
        // Given
        Alert alert = new Alert();

        // When
        alert.setUserId("user999");
        alert.setAlertName("Ping-Pong Activity Alert");
        alert.setAlertMessage("User's transactions bouncing back and forth between two services within 10-minute window");
        alert.setAlertTime("2024-04-23 11:59:59 PM");

        // Then
        assertEquals("user999", alert.getUserId());
        assertEquals("Ping-Pong Activity Alert", alert.getAlertName());
        assertEquals("User's transactions bouncing back and forth between two services within 10-minute window", alert.getAlertMessage());
        assertEquals("2024-04-23 11:59:59 PM", alert.getAlertTime());
    }

    @Test
    @DisplayName("Test getters")
    void testGetters() {
        // Given
        Alert alert = Alert.builder()
                .userId("user111")
                .alertName("Test Alert Name")
                .alertMessage("Test Alert Message")
                .alertTime("2024-04-23 12:00:00 AM")
                .build();

        // When & Then
        assertEquals("user111", alert.getUserId());
        assertEquals("Test Alert Name", alert.getAlertName());
        assertEquals("Test Alert Message", alert.getAlertMessage());
        assertEquals("2024-04-23 12:00:00 AM", alert.getAlertTime());
    }

    @Test
    @DisplayName("Test with null values")
    void testWithNullValues() {
        // When
        Alert alert = Alert.builder()
                .userId(null)
                .alertName(null)
                .alertMessage(null)
                .alertTime(null)
                .build();

        // Then
        assertNotNull(alert);
        assertNull(alert.getUserId());
        assertNull(alert.getAlertName());
        assertNull(alert.getAlertMessage());
        assertNull(alert.getAlertTime());
    }

    @Test
    @DisplayName("Test with empty string values")
    void testWithEmptyStringValues() {
        // When
        Alert alert = Alert.builder()
                .userId("")
                .alertName("")
                .alertMessage("")
                .alertTime("")
                .build();

        // Then
        assertNotNull(alert);
        assertEquals("", alert.getUserId());
        assertEquals("", alert.getAlertName());
        assertEquals("", alert.getAlertMessage());
        assertEquals("", alert.getAlertTime());
    }

    @Test
    @DisplayName("Test toString method")
    void testToString() {
        // Given
        Alert alert = Alert.builder()
                .userId("user123")
                .alertName("Test Alert")
                .alertMessage("Test Message")
                .alertTime("2024-04-23 10:30:45 AM")
                .build();

        // When
        String toString = alert.toString();

        // Then
        assertNotNull(toString);
        assertTrue(toString.contains("Alert"));
        assertTrue(toString.contains("user123"));
        assertTrue(toString.contains("Test Alert"));
        assertTrue(toString.contains("Test Message"));
        assertTrue(toString.contains("2024-04-23 10:30:45 AM"));
    }

    @Test
    @DisplayName("Test equals method - same object")
    void testEqualsSameObject() {
        // Given
        Alert alert = Alert.builder()
                .userId("user123")
                .alertName("Test Alert")
                .alertMessage("Test Message")
                .alertTime("2024-04-23 10:30:45 AM")
                .build();

        // When & Then
        assertEquals(alert, alert);
    }

    @Test
    @DisplayName("Test equals method - equal objects")
    void testEqualsEqualObjects() {
        // Given
        Alert alert1 = Alert.builder()
                .userId("user123")
                .alertName("Test Alert")
                .alertMessage("Test Message")
                .alertTime("2024-04-23 10:30:45 AM")
                .build();

        Alert alert2 = Alert.builder()
                .userId("user123")
                .alertName("Test Alert")
                .alertMessage("Test Message")
                .alertTime("2024-04-23 10:30:45 AM")
                .build();

        // When & Then
        assertEquals(alert1, alert2);
        assertEquals(alert2, alert1);
    }

    @Test
    @DisplayName("Test equals method - different objects")
    void testEqualsDifferentObjects() {
        // Given
        Alert alert1 = Alert.builder()
                .userId("user123")
                .alertName("Test Alert")
                .alertMessage("Test Message")
                .alertTime("2024-04-23 10:30:45 AM")
                .build();

        Alert alert2 = Alert.builder()
                .userId("user456")
                .alertName("Different Alert")
                .alertMessage("Different Message")
                .alertTime("2024-04-23 11:30:45 AM")
                .build();

        // When & Then
        assertNotEquals(alert1, alert2);
    }

    @Test
    @DisplayName("Test equals method - null")
    void testEqualsNull() {
        // Given
        Alert alert = Alert.builder()
                .userId("user123")
                .alertName("Test Alert")
                .alertMessage("Test Message")
                .alertTime("2024-04-23 10:30:45 AM")
                .build();

        // When & Then
        assertNotEquals(alert, null);
    }

    @Test
    @DisplayName("Test equals method - different class")
    void testEqualsDifferentClass() {
        // Given
        Alert alert = Alert.builder()
                .userId("user123")
                .alertName("Test Alert")
                .alertMessage("Test Message")
                .alertTime("2024-04-23 10:30:45 AM")
                .build();

        // When & Then
        assertNotEquals(alert, "string");
    }

    @Test
    @DisplayName("Test hashCode method - equal objects have same hash")
    void testHashCodeEqualObjects() {
        // Given
        Alert alert1 = Alert.builder()
                .userId("user123")
                .alertName("Test Alert")
                .alertMessage("Test Message")
                .alertTime("2024-04-23 10:30:45 AM")
                .build();

        Alert alert2 = Alert.builder()
                .userId("user123")
                .alertName("Test Alert")
                .alertMessage("Test Message")
                .alertTime("2024-04-23 10:30:45 AM")
                .build();

        // When & Then
        assertEquals(alert1.hashCode(), alert2.hashCode());
    }

    @Test
    @DisplayName("Test hashCode method - different objects may have different hash")
    void testHashCodeDifferentObjects() {
        // Given
        Alert alert1 = Alert.builder()
                .userId("user123")
                .alertName("Test Alert")
                .alertMessage("Test Message")
                .alertTime("2024-04-23 10:30:45 AM")
                .build();

        Alert alert2 = Alert.builder()
                .userId("user456")
                .alertName("Different Alert")
                .alertMessage("Different Message")
                .alertTime("2024-04-23 11:30:45 AM")
                .build();

        // When & Then
        assertNotEquals(alert1.hashCode(), alert2.hashCode());
    }

    @Test
    @DisplayName("Test canEqual method")
    void testCanEqual() {
        // Given
        Alert alert1 = Alert.builder()
                .userId("user123")
                .alertName("Test Alert")
                .alertMessage("Test Message")
                .alertTime("2024-04-23 10:30:45 AM")
                .build();

        Alert alert2 = Alert.builder()
                .userId("user123")
                .alertName("Test Alert")
                .alertMessage("Test Message")
                .alertTime("2024-04-23 10:30:45 AM")
                .build();

        // When & Then
        assertTrue(alert1.canEqual(alert2));
    }

    @Test
    @DisplayName("Test with special characters in fields")
    void testWithSpecialCharacters() {
        // When
        Alert alert = Alert.builder()
                .userId("user@123#")
                .alertName("Test <Alert>")
                .alertMessage("Message with & special $ characters")
                .alertTime("2024-04-23 10:30:45 AM")
                .build();

        // Then
        assertNotNull(alert);
        assertEquals("user@123#", alert.getUserId());
        assertEquals("Test <Alert>", alert.getAlertName());
        assertEquals("Message with & special $ characters", alert.getAlertMessage());
    }

    @Test
    @DisplayName("Test with unicode characters")
    void testWithUnicodeCharacters() {
        // When
        Alert alert = Alert.builder()
                .userId("用户123")
                .alertName("测试警报")
                .alertMessage("这是一条测试消息")
                .alertTime("2024-04-23 10:30:45 AM")
                .build();

        // Then
        assertNotNull(alert);
        assertEquals("用户123", alert.getUserId());
        assertEquals("测试警报", alert.getAlertName());
        assertEquals("这是一条测试消息", alert.getAlertMessage());
    }

    @Test
    @DisplayName("Test setter then getter chain")
    void testSetterThenGetterChain() {
        // Given
        Alert alert = new Alert();

        // When
        alert.setUserId("chain1");
        assertEquals("chain1", alert.getUserId());

        alert.setAlertName("chain2");
        assertEquals("chain2", alert.getAlertName());

        alert.setAlertMessage("chain3");
        assertEquals("chain3", alert.getAlertMessage());

        alert.setAlertTime("chain4");
        assertEquals("chain4", alert.getAlertTime());
    }
}