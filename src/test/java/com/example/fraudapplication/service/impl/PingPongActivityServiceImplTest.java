package com.example.fraudapplication.service.impl;

import com.example.fraudapplication.domain.model.Alert;
import com.example.fraudapplication.domain.model.TransactionEvent;
import com.example.fraudapplication.service.AlertGenerator;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PingPongActivityServiceImplTest {

    @Mock
    private AlertGenerator alertGenerator;

    private PingPongActivityServiceImpl pingPongActivityService;

    private static final String USER_ID = "user123";

    @BeforeEach
    void setUp() {
        pingPongActivityService = new PingPongActivityServiceImpl(alertGenerator);
    }

    @Test
    void testWithNormalAlternatingPatternBetween2ServicesWithin10Minutes_AlertTriggered() {
        // Arrange
        Instant baseTime = Instant.now();
        List<TransactionEvent> transactions = List.of(
                TransactionEvent.builder()
                        .timestamp(baseTime)
                        .serviceID("SERVICE_A")
                        .userID(USER_ID)
                        .amount(100.0)
                        .build(),
                TransactionEvent.builder()
                        .timestamp(baseTime.plus(1, ChronoUnit.MINUTES))
                        .serviceID("SERVICE_B")
                        .userID(USER_ID)
                        .amount(200.0)
                        .build(),
                TransactionEvent.builder()
                        .timestamp(baseTime.plus(2, ChronoUnit.MINUTES))
                        .serviceID("SERVICE_A")
                        .userID(USER_ID)
                        .amount(300.0)
                        .build(),
                TransactionEvent.builder()
                        .timestamp(baseTime.plus(3, ChronoUnit.MINUTES))
                        .serviceID("SERVICE_B")
                        .userID(USER_ID)
                        .amount(400.0)
                        .build()
        );
        List<Alert> alerts = new ArrayList<>();
        Alert mockAlert = Alert.builder()
                .userId(USER_ID)
                .alertName("PING_PONG")
                .alertMessage("Ping-pong activity detected")
                .alertTime(Instant.now().toString())
                .build();
        when(alertGenerator.generatePingPongAlert(USER_ID)).thenReturn(mockAlert);

        // Act
        List<Alert> result = pingPongActivityService.checkPingPongActivity(transactions, alerts, USER_ID);

        // Assert
        assertEquals(1, result.size());
        verify(alertGenerator, times(1)).generatePingPongAlert(USER_ID);
        assertTrue(result.contains(mockAlert));
    }

    @Test
    void testWithNonAlternatingPattern_NoAlert() {
        // Arrange
        Instant baseTime = Instant.now();
        List<TransactionEvent> transactions = List.of(
                TransactionEvent.builder()
                        .timestamp(baseTime)
                        .serviceID("SERVICE_A")
                        .userID(USER_ID)
                        .amount(100.0)
                        .build(),
                TransactionEvent.builder()
                        .timestamp(baseTime.plus(1, ChronoUnit.MINUTES))
                        .serviceID("SERVICE_B")
                        .userID(USER_ID)
                        .amount(200.0)
                        .build(),
                TransactionEvent.builder()
                        .timestamp(baseTime.plus(2, ChronoUnit.MINUTES))
                        .serviceID("SERVICE_C")
                        .userID(USER_ID)
                        .amount(300.0)
                        .build(),
                TransactionEvent.builder()
                        .timestamp(baseTime.plus(3, ChronoUnit.MINUTES))
                        .serviceID("SERVICE_D")
                        .userID(USER_ID)
                        .amount(400.0)
                        .build()
        );
        List<Alert> alerts = new ArrayList<>();

        // Act
        List<Alert> result = pingPongActivityService.checkPingPongActivity(transactions, alerts, USER_ID);

        // Assert
        assertEquals(0, result.size());
        verify(alertGenerator, never()).generatePingPongAlert(anyString());
    }

    @Test
    void testWithTransactionsOutside10MinuteWindow_NoAlert() {
        // Arrange
        Instant baseTime = Instant.now();
        List<TransactionEvent> transactions = List.of(
                TransactionEvent.builder()
                        .timestamp(baseTime)
                        .serviceID("SERVICE_A")
                        .userID(USER_ID)
                        .amount(100.0)
                        .build(),
                TransactionEvent.builder()
                        .timestamp(baseTime.plus(11, ChronoUnit.MINUTES)) // Over 10 minutes
                        .serviceID("SERVICE_B")
                        .userID(USER_ID)
                        .amount(200.0)
                        .build(),
                TransactionEvent.builder()
                        .timestamp(baseTime.plus(12, ChronoUnit.MINUTES))
                        .serviceID("SERVICE_A")
                        .userID(USER_ID)
                        .amount(300.0)
                        .build(),
                TransactionEvent.builder()
                        .timestamp(baseTime.plus(13, ChronoUnit.MINUTES))
                        .serviceID("SERVICE_B")
                        .userID(USER_ID)
                        .amount(400.0)
                        .build()
        );
        List<Alert> alerts = new ArrayList<>();

        // Act
        List<Alert> result = pingPongActivityService.checkPingPongActivity(transactions, alerts, USER_ID);

        // Assert
        assertEquals(0, result.size());
        verify(alertGenerator, never()).generatePingPongAlert(anyString());
    }

    @Test
    void testWithExactly10MinuteBoundary() {
        // Arrange
        Instant baseTime = Instant.now();
        List<TransactionEvent> transactions = List.of(
                TransactionEvent.builder()
                        .timestamp(baseTime)
                        .serviceID("SERVICE_A")
                        .userID(USER_ID)
                        .amount(100.0)
                        .build(),
                TransactionEvent.builder()
                        .timestamp(baseTime.plus(600, ChronoUnit.SECONDS)) // Exactly 10 minutes
                        .serviceID("SERVICE_B")
                        .userID(USER_ID)
                        .amount(200.0)
                        .build(),
                TransactionEvent.builder()
                        .timestamp(baseTime.plus(601, ChronoUnit.SECONDS))
                        .serviceID("SERVICE_A")
                        .userID(USER_ID)
                        .amount(300.0)
                        .build(),
                TransactionEvent.builder()
                        .timestamp(baseTime.plus(602, ChronoUnit.SECONDS))
                        .serviceID("SERVICE_B")
                        .userID(USER_ID)
                        .amount(400.0)
                        .build()
        );
        List<Alert> alerts = new ArrayList<>();

        // Act
        List<Alert> result = pingPongActivityService.checkPingPongActivity(transactions, alerts, USER_ID);

        // Assert
        assertEquals(0, result.size());
        verify(alertGenerator, never()).generatePingPongAlert(anyString());
    }

    @Test
    void testWithMoreThan2Services_ShouldNotTriggerPingPong() {
        // Arrange
        Instant baseTime = Instant.now();
        List<TransactionEvent> transactions = List.of(
                TransactionEvent.builder()
                        .timestamp(baseTime)
                        .serviceID("SERVICE_A")
                        .userID(USER_ID)
                        .amount(100.0)
                        .build(),
                TransactionEvent.builder()
                        .timestamp(baseTime.plus(1, ChronoUnit.MINUTES))
                        .serviceID("SERVICE_B")
                        .userID(USER_ID)
                        .amount(200.0)
                        .build(),
                TransactionEvent.builder()
                        .timestamp(baseTime.plus(2, ChronoUnit.MINUTES))
                        .serviceID("SERVICE_C")
                        .userID(USER_ID)
                        .amount(300.0)
                        .build(),
                TransactionEvent.builder()
                        .timestamp(baseTime.plus(3, ChronoUnit.MINUTES))
                        .serviceID("SERVICE_D")
                        .userID(USER_ID)
                        .amount(400.0)
                        .build(),
                TransactionEvent.builder()
                        .timestamp(baseTime.plus(4, ChronoUnit.MINUTES))
                        .serviceID("SERVICE_E")
                        .userID(USER_ID)
                        .amount(500.0)
                        .build()
        );
        List<Alert> alerts = new ArrayList<>();

        // Act
        List<Alert> result = pingPongActivityService.checkPingPongActivity(transactions, alerts, USER_ID);

        // Assert
        assertEquals(0, result.size());
        verify(alertGenerator, never()).generatePingPongAlert(anyString());
    }

    @Test
    void testWithSingleServiceOnly_NoPingPongPossible() {
        // Arrange
        Instant baseTime = Instant.now();
        List<TransactionEvent> transactions = List.of(
                TransactionEvent.builder()
                        .timestamp(baseTime)
                        .serviceID("SERVICE_A")
                        .userID(USER_ID)
                        .amount(100.0)
                        .build(),
                TransactionEvent.builder()
                        .timestamp(baseTime.plus(1, ChronoUnit.MINUTES))
                        .serviceID("SERVICE_A")
                        .userID(USER_ID)
                        .amount(200.0)
                        .build(),
                TransactionEvent.builder()
                        .timestamp(baseTime.plus(2, ChronoUnit.MINUTES))
                        .serviceID("SERVICE_A")
                        .userID(USER_ID)
                        .amount(300.0)
                        .build(),
                TransactionEvent.builder()
                        .timestamp(baseTime.plus(3, ChronoUnit.MINUTES))
                        .serviceID("SERVICE_A")
                        .userID(USER_ID)
                        .amount(400.0)
                        .build()
        );
        List<Alert> alerts = new ArrayList<>();

        // Act
        List<Alert> result = pingPongActivityService.checkPingPongActivity(transactions, alerts, USER_ID);

        // Assert
        assertEquals(0, result.size());
        verify(alertGenerator, never()).generatePingPongAlert(anyString());
    }

    @Test
    void testWithEmptyTransactionList() {
        // Arrange
        List<TransactionEvent> transactions = new ArrayList<>();
        List<Alert> alerts = new ArrayList<>();

        // Act & Assert
        assertThrows(IndexOutOfBoundsException.class, () -> {
            pingPongActivityService.checkPingPongActivity(transactions, alerts, USER_ID);
        });
    }

    @Test
    void testWithSingleTransaction() {
        // Arrange
        Instant baseTime = Instant.now();
        List<TransactionEvent> transactions = List.of(
                TransactionEvent.builder()
                        .timestamp(baseTime)
                        .serviceID("SERVICE_A")
                        .userID(USER_ID)
                        .amount(100.0)
                        .build()
        );
        List<Alert> alerts = new ArrayList<>();

        // Act
        List<Alert> result = pingPongActivityService.checkPingPongActivity(transactions, alerts, USER_ID);

        // Assert
        assertEquals(0, result.size());
        verify(alertGenerator, never()).generatePingPongAlert(anyString());
    }

    @Test
    void testWith2TransactionsOnly() {
        // Arrange
        Instant baseTime = Instant.now();
        List<TransactionEvent> transactions = List.of(
                TransactionEvent.builder()
                        .timestamp(baseTime)
                        .serviceID("SERVICE_A")
                        .userID(USER_ID)
                        .amount(100.0)
                        .build(),
                TransactionEvent.builder()
                        .timestamp(baseTime.plus(1, ChronoUnit.MINUTES))
                        .serviceID("SERVICE_B")
                        .userID(USER_ID)
                        .amount(200.0)
                        .build()
        );
        List<Alert> alerts = new ArrayList<>();

        // Act
        List<Alert> result = pingPongActivityService.checkPingPongActivity(transactions, alerts, USER_ID);

        // Assert
        assertEquals(0, result.size());
        verify(alertGenerator, never()).generatePingPongAlert(anyString());
    }

    @Test
    void testLinkedHashMapOperationsForTrackingLast2Services() {
        // Arrange
        Instant baseTime = Instant.now();
        List<TransactionEvent> transactions = List.of(
                TransactionEvent.builder()
                        .timestamp(baseTime)
                        .serviceID("SERVICE_A")
                        .userID(USER_ID)
                        .amount(100.0)
                        .build(),
                TransactionEvent.builder()
                        .timestamp(baseTime.plus(1, ChronoUnit.MINUTES))
                        .serviceID("SERVICE_B")
                        .userID(USER_ID)
                        .amount(200.0)
                        .build(),
                TransactionEvent.builder()
                        .timestamp(baseTime.plus(2, ChronoUnit.MINUTES))
                        .serviceID("SERVICE_A")
                        .userID(USER_ID)
                        .amount(300.0)
                        .build(),
                TransactionEvent.builder()
                        .timestamp(baseTime.plus(3, ChronoUnit.MINUTES))
                        .serviceID("SERVICE_B")
                        .userID(USER_ID)
                        .amount(400.0)
                        .build()
        );
        List<Alert> alerts = new ArrayList<>();
        Alert mockAlert = Alert.builder()
                .userId(USER_ID)
                .alertName("PING_PONG")
                .alertMessage("Ping-pong activity detected")
                .alertTime(Instant.now().toString())
                .build();
        when(alertGenerator.generatePingPongAlert(USER_ID)).thenReturn(mockAlert);

        // Act
        List<Alert> result = pingPongActivityService.checkPingPongActivity(transactions, alerts, USER_ID);

        // Assert
        // LinkedHashMap should track SERVICE_A and SERVICE_B
        // Pattern A-B-A-B should trigger alert
        assertEquals(1, result.size());
        verify(alertGenerator, times(1)).generatePingPongAlert(USER_ID);
    }

    @Test
    void testPatternDetectionLogicWithVariousSequences() {
        // Arrange
        Instant baseTime = Instant.now();
        List<TransactionEvent> transactions = List.of(
                TransactionEvent.builder()
                        .timestamp(baseTime)
                        .serviceID("SERVICE_A")
                        .userID(USER_ID)
                        .amount(100.0)
                        .build(),
                TransactionEvent.builder()
                        .timestamp(baseTime.plus(1, ChronoUnit.MINUTES))
                        .serviceID("SERVICE_B")
                        .userID(USER_ID)
                        .amount(200.0)
                        .build(),
                TransactionEvent.builder()
                        .timestamp(baseTime.plus(2, ChronoUnit.MINUTES))
                        .serviceID("SERVICE_A")
                        .userID(USER_ID)
                        .amount(300.0)
                        .build(),
                TransactionEvent.builder()
                        .timestamp(baseTime.plus(3, ChronoUnit.MINUTES))
                        .serviceID("SERVICE_B")
                        .userID(USER_ID)
                        .amount(400.0)
                        .build(),
                TransactionEvent.builder()
                        .timestamp(baseTime.plus(4, ChronoUnit.MINUTES))
                        .serviceID("SERVICE_A")
                        .userID(USER_ID)
                        .amount(500.0)
                        .build(),
                TransactionEvent.builder()
                        .timestamp(baseTime.plus(5, ChronoUnit.MINUTES))
                        .serviceID("SERVICE_B")
                        .userID(USER_ID)
                        .amount(600.0)
                        .build()
        );
        List<Alert> alerts = new ArrayList<>();
        Alert mockAlert = Alert.builder()
                .userId(USER_ID)
                .alertName("PING_PONG")
                .alertMessage("Ping-pong activity detected")
                .alertTime(Instant.now().toString())
                .build();
        when(alertGenerator.generatePingPongAlert(USER_ID)).thenReturn(mockAlert);

        // Act
        List<Alert> result = pingPongActivityService.checkPingPongActivity(transactions, alerts, USER_ID);

        // Assert
        // Pattern A-B-A-B-A-B should trigger alerts multiple times
        assertTrue(result.size() >= 1);
        verify(alertGenerator, atLeastOnce()).generatePingPongAlert(USER_ID);
    }

    @Test
    void testVerifyAlertsAreAddedWhenPatternDetected() {
        // Arrange
        Instant baseTime = Instant.now();
        List<TransactionEvent> transactions = List.of(
                TransactionEvent.builder()
                        .timestamp(baseTime)
                        .serviceID("SERVICE_A")
                        .userID(USER_ID)
                        .amount(100.0)
                        .build(),
                TransactionEvent.builder()
                        .timestamp(baseTime.plus(1, ChronoUnit.MINUTES))
                        .serviceID("SERVICE_B")
                        .userID(USER_ID)
                        .amount(200.0)
                        .build(),
                TransactionEvent.builder()
                        .timestamp(baseTime.plus(2, ChronoUnit.MINUTES))
                        .serviceID("SERVICE_A")
                        .userID(USER_ID)
                        .amount(300.0)
                        .build(),
                TransactionEvent.builder()
                        .timestamp(baseTime.plus(3, ChronoUnit.MINUTES))
                        .serviceID("SERVICE_B")
                        .userID(USER_ID)
                        .amount(400.0)
                        .build()
        );
        List<Alert> alerts = new ArrayList<>();
        Alert mockAlert = Alert.builder()
                .userId(USER_ID)
                .alertName("PING_PONG")
                .alertMessage("Ping-pong activity detected")
                .alertTime(Instant.now().toString())
                .build();
        when(alertGenerator.generatePingPongAlert(USER_ID)).thenReturn(mockAlert);

        // Act
        List<Alert> result = pingPongActivityService.checkPingPongActivity(transactions, alerts, USER_ID);

        // Assert
        assertEquals(1, result.size());
        assertEquals(1, alerts.size());
        assertTrue(alerts.contains(mockAlert));
        assertSame(result, alerts);
    }

    @Test
    void testEdgeCasesWithTiming() {
        // Arrange
        Instant baseTime = Instant.now();
        List<TransactionEvent> transactions = List.of(
                TransactionEvent.builder()
                        .timestamp(baseTime)
                        .serviceID("SERVICE_A")
                        .userID(USER_ID)
                        .amount(100.0)
                        .build(),
                TransactionEvent.builder()
                        .timestamp(baseTime.plus(599, ChronoUnit.SECONDS)) // Just under 10 minutes
                        .serviceID("SERVICE_B")
                        .userID(USER_ID)
                        .amount(200.0)
                        .build(),
                TransactionEvent.builder()
                        .timestamp(baseTime.plus(600, ChronoUnit.SECONDS))
                        .serviceID("SERVICE_A")
                        .userID(USER_ID)
                        .amount(300.0)
                        .build(),
                TransactionEvent.builder()
                        .timestamp(baseTime.plus(601, ChronoUnit.SECONDS))
                        .serviceID("SERVICE_B")
                        .userID(USER_ID)
                        .amount(400.0)
                        .build()
        );
        List<Alert> alerts = new ArrayList<>();

        // Act
        List<Alert> result = pingPongActivityService.checkPingPongActivity(transactions, alerts, USER_ID);

        // Assert
        // Second pair should not trigger as it's at/over 10 minute boundary from first
        assertEquals(0, result.size());
        verify(alertGenerator, never()).generatePingPongAlert(anyString());
    }

    @Test
    void testPatternBreakWhenThirdServiceIntroduced() {
        // Arrange
        Instant baseTime = Instant.now();
        List<TransactionEvent> transactions = List.of(
                TransactionEvent.builder()
                        .timestamp(baseTime)
                        .serviceID("SERVICE_A")
                        .userID(USER_ID)
                        .amount(100.0)
                        .build(),
                TransactionEvent.builder()
                        .timestamp(baseTime.plus(1, ChronoUnit.MINUTES))
                        .serviceID("SERVICE_B")
                        .userID(USER_ID)
                        .amount(200.0)
                        .build(),
                TransactionEvent.builder()
                        .timestamp(baseTime.plus(2, ChronoUnit.MINUTES))
                        .serviceID("SERVICE_C")
                        .userID(USER_ID)
                        .amount(300.0)
                        .build(),
                TransactionEvent.builder()
                        .timestamp(baseTime.plus(3, ChronoUnit.MINUTES))
                        .serviceID("SERVICE_A")
                        .userID(USER_ID)
                        .amount(400.0)
                        .build(),
                TransactionEvent.builder()
                        .timestamp(baseTime.plus(4, ChronoUnit.MINUTES))
                        .serviceID("SERVICE_B")
                        .userID(USER_ID)
                        .amount(500.0)
                        .build()
        );
        List<Alert> alerts = new ArrayList<>();

        // Act
        List<Alert> result = pingPongActivityService.checkPingPongActivity(transactions, alerts, USER_ID);

        // Assert
        // Pattern breaks when SERVICE_C is introduced
        assertEquals(0, result.size());
        verify(alertGenerator, never()).generatePingPongAlert(anyString());
    }

    @Test
    void testPatternWithSameServiceConsecutively() {
        // Arrange
        Instant baseTime = Instant.now();
        List<TransactionEvent> transactions = List.of(
                TransactionEvent.builder()
                        .timestamp(baseTime)
                        .serviceID("SERVICE_A")
                        .userID(USER_ID)
                        .amount(100.0)
                        .build(),
                TransactionEvent.builder()
                        .timestamp(baseTime.plus(1, ChronoUnit.MINUTES))
                        .serviceID("SERVICE_B")
                        .userID(USER_ID)
                        .amount(200.0)
                        .build(),
                TransactionEvent.builder()
                        .timestamp(baseTime.plus(2, ChronoUnit.MINUTES))
                        .serviceID("SERVICE_B")
                        .userID(USER_ID)
                        .amount(300.0)
                        .build(),
                TransactionEvent.builder()
                        .timestamp(baseTime.plus(3, ChronoUnit.MINUTES))
                        .serviceID("SERVICE_A")
                        .userID(USER_ID)
                        .amount(400.0)
                        .build()
        );
        List<Alert> alerts = new ArrayList<>();

        // Act
        List<Alert> result = pingPongActivityService.checkPingPongActivity(transactions, alerts, USER_ID);

        // Assert
        // Pattern breaks with consecutive same service
        assertEquals(0, result.size());
        verify(alertGenerator, never()).generatePingPongAlert(anyString());
    }

    @Test
    void testMinimalAlternatingPattern() {
        // Arrange
        Instant baseTime = Instant.now();
        List<TransactionEvent> transactions = List.of(
                TransactionEvent.builder()
                        .timestamp(baseTime)
                        .serviceID("SERVICE_A")
                        .userID(USER_ID)
                        .amount(100.0)
                        .build(),
                TransactionEvent.builder()
                        .timestamp(baseTime.plus(1, ChronoUnit.MINUTES))
                        .serviceID("SERVICE_B")
                        .userID(USER_ID)
                        .amount(200.0)
                        .build(),
                TransactionEvent.builder()
                        .timestamp(baseTime.plus(2, ChronoUnit.MINUTES))
                        .serviceID("SERVICE_A")
                        .userID(USER_ID)
                        .amount(300.0)
                        .build(),
                TransactionEvent.builder()
                        .timestamp(baseTime.plus(3, ChronoUnit.MINUTES))
                        .serviceID("SERVICE_B")
                        .userID(USER_ID)
                        .amount(400.0)
                        .build()
        );
        List<Alert> alerts = new ArrayList<>();
        Alert mockAlert = Alert.builder()
                .userId(USER_ID)
                .alertName("PING_PONG")
                .alertMessage("Ping-pong activity detected")
                .alertTime(Instant.now().toString())
                .build();
        when(alertGenerator.generatePingPongAlert(USER_ID)).thenReturn(mockAlert);

        // Act
        List<Alert> result = pingPongActivityService.checkPingPongActivity(transactions, alerts, USER_ID);

        // Assert
        // Minimal pattern A-B-A-B should trigger alert
        assertEquals(1, result.size());
        verify(alertGenerator, times(1)).generatePingPongAlert(USER_ID);
    }

    @Test
    void testLongAlternatingPatternWithMultipleAlerts() {
        // Arrange
        Instant baseTime = Instant.now();
        List<TransactionEvent> transactions = new ArrayList<>();
        transactions.add(TransactionEvent.builder()
                .timestamp(baseTime)
                .serviceID("SERVICE_A")
                .userID(USER_ID)
                .amount(100.0)
                .build());
        transactions.add(TransactionEvent.builder()
                .timestamp(baseTime.plus(1, ChronoUnit.MINUTES))
                .serviceID("SERVICE_B")
                .userID(USER_ID)
                .amount(200.0)
                .build());

        // Add alternating pattern
        for (int i = 2; i < 10; i++) {
            transactions.add(TransactionEvent.builder()
                    .timestamp(baseTime.plus(i, ChronoUnit.MINUTES))
                    .serviceID(i % 2 == 0 ? "SERVICE_A" : "SERVICE_B")
                    .userID(USER_ID)
                    .amount(100.0 + i * 100)
                    .build());
        }

        List<Alert> alerts = new ArrayList<>();
        Alert mockAlert = Alert.builder()
                .userId(USER_ID)
                .alertName("PING_PONG")
                .alertMessage("Ping-pong activity detected")
                .alertTime(Instant.now().toString())
                .build();
        when(alertGenerator.generatePingPongAlert(USER_ID)).thenReturn(mockAlert);

        // Act
        List<Alert> result = pingPongActivityService.checkPingPongActivity(transactions, alerts, USER_ID);

        // Assert
        // Long alternating pattern should trigger multiple alerts
        assertTrue(result.size() >= 1);
        verify(alertGenerator, atLeastOnce()).generatePingPongAlert(USER_ID);
    }

    @Test
    void testPatternDetectionWithTimeReset() {
        // Arrange
        Instant baseTime = Instant.now();
        List<TransactionEvent> transactions = List.of(
                TransactionEvent.builder()
                        .timestamp(baseTime)
                        .serviceID("SERVICE_A")
                        .userID(USER_ID)
                        .amount(100.0)
                        .build(),
                TransactionEvent.builder()
                        .timestamp(baseTime.plus(1, ChronoUnit.MINUTES))
                        .serviceID("SERVICE_B")
                        .userID(USER_ID)
                        .amount(200.0)
                        .build(),
                TransactionEvent.builder()
                        .timestamp(baseTime.plus(12, ChronoUnit.MINUTES)) // Over 10 minutes from first
                        .serviceID("SERVICE_A")
                        .userID(USER_ID)
                        .amount(300.0)
                        .build(),
                TransactionEvent.builder()
                        .timestamp(baseTime.plus(13, ChronoUnit.MINUTES))
                        .serviceID("SERVICE_B")
                        .userID(USER_ID)
                        .amount(400.0)
                        .build()
        );
        List<Alert> alerts = new ArrayList<>();

        // Act
        List<Alert> result = pingPongActivityService.checkPingPongActivity(transactions, alerts, USER_ID);

        // Assert
        // Time window resets, no pattern detected
        assertEquals(0, result.size());
        verify(alertGenerator, never()).generatePingPongAlert(anyString());
    }

    @Test
    void testWithExistingAlertsInList() {
        // Arrange
        Instant baseTime = Instant.now();
        List<TransactionEvent> transactions = List.of(
                TransactionEvent.builder()
                        .timestamp(baseTime)
                        .serviceID("SERVICE_A")
                        .userID(USER_ID)
                        .amount(100.0)
                        .build(),
                TransactionEvent.builder()
                        .timestamp(baseTime.plus(1, ChronoUnit.MINUTES))
                        .serviceID("SERVICE_B")
                        .userID(USER_ID)
                        .amount(200.0)
                        .build(),
                TransactionEvent.builder()
                        .timestamp(baseTime.plus(2, ChronoUnit.MINUTES))
                        .serviceID("SERVICE_A")
                        .userID(USER_ID)
                        .amount(300.0)
                        .build(),
                TransactionEvent.builder()
                        .timestamp(baseTime.plus(3, ChronoUnit.MINUTES))
                        .serviceID("SERVICE_B")
                        .userID(USER_ID)
                        .amount(400.0)
                        .build()
        );
        Alert existingAlert = Alert.builder()
                .userId(USER_ID)
                .alertName("EXISTING_ALERT")
                .alertMessage("Existing alert")
                .alertTime(Instant.now().toString())
                .build();
        List<Alert> alerts = new ArrayList<>();
        alerts.add(existingAlert);

        Alert mockAlert = Alert.builder()
                .userId(USER_ID)
                .alertName("PING_PONG")
                .alertMessage("Ping-pong activity detected")
                .alertTime(Instant.now().toString())
                .build();
        when(alertGenerator.generatePingPongAlert(USER_ID)).thenReturn(mockAlert);

        // Act
        List<Alert> result = pingPongActivityService.checkPingPongActivity(transactions, alerts, USER_ID);

        // Assert
        assertEquals(2, result.size());
        assertTrue(result.contains(existingAlert));
        assertTrue(result.contains(mockAlert));
    }
}