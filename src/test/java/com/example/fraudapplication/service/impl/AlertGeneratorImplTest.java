package com.example.fraudapplication.service.impl;

import com.example.fraudapplication.domain.enums.AlertName;
import com.example.fraudapplication.domain.model.Alert;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class AlertGeneratorImplTest {

    private AlertGeneratorImpl alertGenerator;

    private static final String TEST_USER_ID = "test-user-123";
    private DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd h:mm:ss a");

    @BeforeEach
    void setUp() {
        alertGenerator = new AlertGeneratorImpl();
    }

    @Test
    void testGenerateHighTransactionAlert_AllFieldsSetCorrectly() {
        // When
        Alert alert = alertGenerator.generateHighTransactionAlert(TEST_USER_ID);

        // Then
        assertNotNull(alert);
        assertEquals(TEST_USER_ID, alert.getUserId());
        assertEquals(AlertName.HIGH_TRANSACTION.getAlertName(), alert.getAlertName());
        assertEquals(AlertName.HIGH_TRANSACTION.getAlertMessage(), alert.getAlertMessage());
        assertNotNull(alert.getAlertTime());
    }

    @Test
    void testGenerateHighTransactionAlert_AlertNameMatchesEnum() {
        // When
        Alert alert = alertGenerator.generateHighTransactionAlert(TEST_USER_ID);

        // Then
        assertEquals("High Transaction Alert", alert.getAlertName());
        assertEquals(AlertName.HIGH_TRANSACTION.getAlertName(), alert.getAlertName());
    }

    @Test
    void testGenerateHighTransactionAlert_AlertMessageMatchesEnum() {
        // When
        Alert alert = alertGenerator.generateHighTransactionAlert(TEST_USER_ID);

        // Then
        assertEquals("Transaction amount is 5x above the user's average in the last 24 hours",
                alert.getAlertMessage());
        assertEquals(AlertName.HIGH_TRANSACTION.getAlertMessage(), alert.getAlertMessage());
    }

    @Test
    void testGenerateHighTransactionAlert_AlertTimeIsCurrentTime() {
        // When
        LocalDateTime beforeCall = LocalDateTime.now();
        Alert alert = alertGenerator.generateHighTransactionAlert(TEST_USER_ID);
        LocalDateTime afterCall = LocalDateTime.now();

        // Then
        assertNotNull(alert.getAlertTime());
        LocalDateTime alertTime = LocalDateTime.parse(alert.getAlertTime(), formatter);
        
        // Verify alert time is within a reasonable range of current time
        assertFalse(alertTime.isBefore(beforeCall.minusSeconds(1)));
        assertFalse(alertTime.isAfter(afterCall.plusSeconds(1)));
    }

    @Test
    void testGenerateHighTransactionAlert_DifferentUserIds() {
        // When
        Alert alert1 = alertGenerator.generateHighTransactionAlert("user1");
        Alert alert2 = alertGenerator.generateHighTransactionAlert("user2");

        // Then
        assertEquals("user1", alert1.getUserId());
        assertEquals("user2", alert2.getUserId());
        assertEquals(alert1.getAlertName(), alert2.getAlertName());
        assertEquals(alert1.getAlertMessage(), alert2.getAlertMessage());
    }

    @Test
    void testGenerateMultipleServiceAlert_AllFieldsSetCorrectly() {
        // When
        Alert alert = alertGenerator.generateMultipleServiceAlert(TEST_USER_ID);

        // Then
        assertNotNull(alert);
        assertEquals(TEST_USER_ID, alert.getUserId());
        assertEquals(AlertName.MULTIPLE_SERVICE.getAlertName(), alert.getAlertName());
        assertEquals(AlertName.MULTIPLE_SERVICE.getAlertMessage(), alert.getAlertMessage());
        assertNotNull(alert.getAlertTime());
    }

    @Test
    void testGenerateMultipleServiceAlert_AlertNameMatchesEnum() {
        // When
        Alert alert = alertGenerator.generateMultipleServiceAlert(TEST_USER_ID);

        // Then
        assertEquals("Multiple Service Alert", alert.getAlertName());
        assertEquals(AlertName.MULTIPLE_SERVICE.getAlertName(), alert.getAlertName());
    }

    @Test
    void testGenerateMultipleServiceAlert_AlertMessageMatchesEnum() {
        // When
        Alert alert = alertGenerator.generateMultipleServiceAlert(TEST_USER_ID);

        // Then
        assertEquals("User conducting transaction in more than 3 distinct services within 5-minute window ",
                alert.getAlertMessage());
        assertEquals(AlertName.MULTIPLE_SERVICE.getAlertMessage(), alert.getAlertMessage());
    }

    @Test
    void testGenerateMultipleServiceAlert_AlertTimeIsCurrentTime() {
        // When
        LocalDateTime beforeCall = LocalDateTime.now();
        Alert alert = alertGenerator.generateMultipleServiceAlert(TEST_USER_ID);
        LocalDateTime afterCall = LocalDateTime.now();

        // Then
        assertNotNull(alert.getAlertTime());
        LocalDateTime alertTime = LocalDateTime.parse(alert.getAlertTime(), formatter);
        
        // Verify alert time is within a reasonable range of current time
        assertFalse(alertTime.isBefore(beforeCall.minusSeconds(1)));
        assertFalse(alertTime.isAfter(afterCall.plusSeconds(1)));
    }

    @Test
    void testGeneratePingPongAlert_AllFieldsSetCorrectly() {
        // When
        Alert alert = alertGenerator.generatePingPongAlert(TEST_USER_ID);

        // Then
        assertNotNull(alert);
        assertEquals(TEST_USER_ID, alert.getUserId());
        assertEquals(AlertName.PING_PONG.getAlertName(), alert.getAlertName());
        assertEquals(AlertName.PING_PONG.getAlertMessage(), alert.getAlertMessage());
        assertNotNull(alert.getAlertTime());
    }

    @Test
    void testGeneratePingPongAlert_AlertNameMatchesEnum() {
        // When
        Alert alert = alertGenerator.generatePingPongAlert(TEST_USER_ID);

        // Then
        assertEquals("Ping-Pong Activity Alert", alert.getAlertName());
        assertEquals(AlertName.PING_PONG.getAlertName(), alert.getAlertName());
    }

    @Test
    void testGeneratePingPongAlert_AlertMessageMatchesEnum() {
        // When
        Alert alert = alertGenerator.generatePingPongAlert(TEST_USER_ID);

        // Then
        assertEquals("User's transactions bouncing back and forth between two services within 10-minute window",
                alert.getAlertMessage());
        assertEquals(AlertName.PING_PONG.getAlertMessage(), alert.getAlertMessage());
    }

    @Test
    void testGeneratePingPongAlert_AlertTimeIsCurrentTime() {
        // When
        LocalDateTime beforeCall = LocalDateTime.now();
        Alert alert = alertGenerator.generatePingPongAlert(TEST_USER_ID);
        LocalDateTime afterCall = LocalDateTime.now();

        // Then
        assertNotNull(alert.getAlertTime());
        LocalDateTime alertTime = LocalDateTime.parse(alert.getAlertTime(), formatter);
        
        // Verify alert time is within a reasonable range of current time
        assertFalse(alertTime.isBefore(beforeCall.minusSeconds(1)));
        assertFalse(alertTime.isAfter(afterCall.plusSeconds(1)));
    }

    @Test
    void testAllAlertTypesHaveDistinctAlertNames() {
        // When
        Alert highTransactionAlert = alertGenerator.generateHighTransactionAlert(TEST_USER_ID);
        Alert multipleServiceAlert = alertGenerator.generateMultipleServiceAlert(TEST_USER_ID);
        Alert pingPongAlert = alertGenerator.generatePingPongAlert(TEST_USER_ID);

        // Then
        assertNotEquals(highTransactionAlert.getAlertName(), multipleServiceAlert.getAlertName());
        assertNotEquals(highTransactionAlert.getAlertName(), pingPongAlert.getAlertName());
        assertNotEquals(multipleServiceAlert.getAlertName(), pingPongAlert.getAlertName());
    }

    @Test
    void testAllAlertTypesHaveDistinctAlertMessages() {
        // When
        Alert highTransactionAlert = alertGenerator.generateHighTransactionAlert(TEST_USER_ID);
        Alert multipleServiceAlert = alertGenerator.generateMultipleServiceAlert(TEST_USER_ID);
        Alert pingPongAlert = alertGenerator.generatePingPongAlert(TEST_USER_ID);

        // Then
        assertNotEquals(highTransactionAlert.getAlertMessage(), multipleServiceAlert.getAlertMessage());
        assertNotEquals(highTransactionAlert.getAlertMessage(), pingPongAlert.getAlertMessage());
        assertNotEquals(multipleServiceAlert.getAlertMessage(), pingPongAlert.getAlertMessage());
    }

    @Test
    void testAlertTimeFormatIsValid() {
        // When
        Alert alert = alertGenerator.generateHighTransactionAlert(TEST_USER_ID);

        // Then
        assertNotNull(alert.getAlertTime());
        // Verify the format by parsing it
        assertDoesNotThrow(() -> LocalDateTime.parse(alert.getAlertTime(), formatter));
    }

    @Test
    void testGenerateHighTransactionAlert_WithNullUserId() {
        // When
        Alert alert = alertGenerator.generateHighTransactionAlert(null);

        // Then
        assertNotNull(alert);
        assertNull(alert.getUserId());
        assertEquals(AlertName.HIGH_TRANSACTION.getAlertName(), alert.getAlertName());
        assertEquals(AlertName.HIGH_TRANSACTION.getAlertMessage(), alert.getAlertMessage());
        assertNotNull(alert.getAlertTime());
    }

    @Test
    void testGenerateMultipleServiceAlert_WithNullUserId() {
        // When
        Alert alert = alertGenerator.generateMultipleServiceAlert(null);

        // Then
        assertNotNull(alert);
        assertNull(alert.getUserId());
        assertEquals(AlertName.MULTIPLE_SERVICE.getAlertName(), alert.getAlertName());
        assertEquals(AlertName.MULTIPLE_SERVICE.getAlertMessage(), alert.getAlertMessage());
        assertNotNull(alert.getAlertTime());
    }

    @Test
    void testGeneratePingPongAlert_WithNullUserId() {
        // When
        Alert alert = alertGenerator.generatePingPongAlert(null);

        // Then
        assertNotNull(alert);
        assertNull(alert.getUserId());
        assertEquals(AlertName.PING_PONG.getAlertName(), alert.getAlertName());
        assertEquals(AlertName.PING_PONG.getAlertMessage(), alert.getAlertMessage());
        assertNotNull(alert.getAlertTime());
    }

    @Test
    void testGenerateHighTransactionAlert_WithEmptyUserId() {
        // When
        Alert alert = alertGenerator.generateHighTransactionAlert("");

        // Then
        assertNotNull(alert);
        assertEquals("", alert.getUserId());
        assertEquals(AlertName.HIGH_TRANSACTION.getAlertName(), alert.getAlertName());
        assertEquals(AlertName.HIGH_TRANSACTION.getAlertMessage(), alert.getAlertMessage());
        assertNotNull(alert.getAlertTime());
    }

    @Test
    void testMultipleCallsGenerateDifferentAlertTimes() throws InterruptedException {
        // When
        Alert alert1 = alertGenerator.generateHighTransactionAlert(TEST_USER_ID);
        Thread.sleep(10); // Small delay to ensure time difference
        Alert alert2 = alertGenerator.generateHighTransactionAlert(TEST_USER_ID);

        // Then
        assertNotNull(alert1.getAlertTime());
        assertNotNull(alert2.getAlertTime());
        assertNotEquals(alert1.getAlertTime(), alert2.getAlertTime());
    }
}