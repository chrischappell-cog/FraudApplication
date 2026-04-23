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
class MultipleServiceTransactionImplTest {

    @Mock
    private AlertGenerator alertGenerator;

    private MultipleServiceTransactionImpl multipleServiceTransaction;

    private static final String USER_ID = "user123";

    @BeforeEach
    void setUp() {
        multipleServiceTransaction = new MultipleServiceTransactionImpl(alertGenerator);
    }

    @Test
    void testWithLessThan3DistinctServicesIn5MinuteWindow_NoAlert() {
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
                        .timestamp(baseTime.plus(2, ChronoUnit.MINUTES))
                        .serviceID("SERVICE_B")
                        .userID(USER_ID)
                        .amount(200.0)
                        .build(),
                TransactionEvent.builder()
                        .timestamp(baseTime.plus(4, ChronoUnit.MINUTES))
                        .serviceID("SERVICE_C")
                        .userID(USER_ID)
                        .amount(300.0)
                        .build()
        );
        List<Alert> alerts = new ArrayList<>();

        // Act
        List<Alert> result = multipleServiceTransaction.checkMultipleServiceTransactions(transactions, alerts, USER_ID);

        // Assert
        assertEquals(0, result.size());
        verify(alertGenerator, never()).generateMultipleServiceAlert(anyString());
    }

    @Test
    void testWithMoreThan3DistinctServicesIn5MinuteWindow_AlertTriggered() {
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
        Alert mockAlert = Alert.builder()
                .userId(USER_ID)
                .alertName("MULTIPLE_SERVICE")
                .alertMessage("Multiple services detected")
                .alertTime(Instant.now().toString())
                .build();
        when(alertGenerator.generateMultipleServiceAlert(USER_ID)).thenReturn(mockAlert);

        // Act
        List<Alert> result = multipleServiceTransaction.checkMultipleServiceTransactions(transactions, alerts, USER_ID);

        // Assert
        assertEquals(1, result.size());
        verify(alertGenerator, times(1)).generateMultipleServiceAlert(USER_ID);
        assertTrue(result.contains(mockAlert));
    }

    @Test
    void testWithExactly3DistinctServices_NoAlert() {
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
                        .build()
        );
        List<Alert> alerts = new ArrayList<>();

        // Act
        List<Alert> result = multipleServiceTransaction.checkMultipleServiceTransactions(transactions, alerts, USER_ID);

        // Assert
        assertEquals(0, result.size());
        verify(alertGenerator, never()).generateMultipleServiceAlert(anyString());
    }

    @Test
    void testWithTransactionsExactlyAt5MinuteBoundary() {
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
                        .timestamp(baseTime.plus(300, ChronoUnit.SECONDS)) // Exactly 5 minutes
                        .serviceID("SERVICE_B")
                        .userID(USER_ID)
                        .amount(200.0)
                        .build()
        );
        List<Alert> alerts = new ArrayList<>();

        // Act
        List<Alert> result = multipleServiceTransaction.checkMultipleServiceTransactions(transactions, alerts, USER_ID);

        // Assert
        assertEquals(0, result.size());
        verify(alertGenerator, never()).generateMultipleServiceAlert(anyString());
    }

    @Test
    void testWithTransactionsJustOver5MinuteWindow_WindowResets() {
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
                        .timestamp(baseTime.plus(301, ChronoUnit.SECONDS)) // Just over 5 minutes
                        .serviceID("SERVICE_B")
                        .userID(USER_ID)
                        .amount(200.0)
                        .build(),
                TransactionEvent.builder()
                        .timestamp(baseTime.plus(302, ChronoUnit.SECONDS))
                        .serviceID("SERVICE_C")
                        .userID(USER_ID)
                        .amount(300.0)
                        .build(),
                TransactionEvent.builder()
                        .timestamp(baseTime.plus(303, ChronoUnit.SECONDS))
                        .serviceID("SERVICE_D")
                        .userID(USER_ID)
                        .amount(400.0)
                        .build(),
                TransactionEvent.builder()
                        .timestamp(baseTime.plus(304, ChronoUnit.SECONDS))
                        .serviceID("SERVICE_E")
                        .userID(USER_ID)
                        .amount(500.0)
                        .build()
        );
        List<Alert> alerts = new ArrayList<>();

        // Act
        List<Alert> result = multipleServiceTransaction.checkMultipleServiceTransactions(transactions, alerts, USER_ID);

        // Assert
        // Since window resets after 5 minutes, we should have SERVICE_B as base and 4 more services in window
        assertEquals(1, result.size());
        verify(alertGenerator, times(1)).generateMultipleServiceAlert(USER_ID);
    }

    @Test
    void testTimeWindowResetLogicWhenDurationGreaterThan5Minutes() {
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
                        .timestamp(baseTime.plus(6, ChronoUnit.MINUTES)) // Over 5 minutes
                        .serviceID("SERVICE_B")
                        .userID(USER_ID)
                        .amount(200.0)
                        .build(),
                TransactionEvent.builder()
                        .timestamp(baseTime.plus(7, ChronoUnit.MINUTES))
                        .serviceID("SERVICE_C")
                        .userID(USER_ID)
                        .amount(300.0)
                        .build(),
                TransactionEvent.builder()
                        .timestamp(baseTime.plus(8, ChronoUnit.MINUTES))
                        .serviceID("SERVICE_D")
                        .userID(USER_ID)
                        .amount(400.0)
                        .build(),
                TransactionEvent.builder()
                        .timestamp(baseTime.plus(9, ChronoUnit.MINUTES))
                        .serviceID("SERVICE_E")
                        .userID(USER_ID)
                        .amount(500.0)
                        .build()
        );
        List<Alert> alerts = new ArrayList<>();
        Alert mockAlert = Alert.builder()
                .userId(USER_ID)
                .alertName("MULTIPLE_SERVICE")
                .alertMessage("Multiple services detected")
                .alertTime(Instant.now().toString())
                .build();
        when(alertGenerator.generateMultipleServiceAlert(USER_ID)).thenReturn(mockAlert);

        // Act
        List<Alert> result = multipleServiceTransaction.checkMultipleServiceTransactions(transactions, alerts, USER_ID);

        // Assert
        // Window resets at SERVICE_B, then we add 4 more distinct services
        assertEquals(1, result.size());
        verify(alertGenerator, times(1)).generateMultipleServiceAlert(USER_ID);
    }

    @Test
    void testWithSameServiceRepeated_ShouldNotCountAsDistinct() {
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
                        .build(),
                TransactionEvent.builder()
                        .timestamp(baseTime.plus(4, ChronoUnit.MINUTES))
                        .serviceID("SERVICE_A")
                        .userID(USER_ID)
                        .amount(500.0)
                        .build()
        );
        List<Alert> alerts = new ArrayList<>();

        // Act
        List<Alert> result = multipleServiceTransaction.checkMultipleServiceTransactions(transactions, alerts, USER_ID);

        // Assert
        assertEquals(0, result.size());
        verify(alertGenerator, never()).generateMultipleServiceAlert(anyString());
    }

    @Test
    void testWithEmptyTransactionList() {
        // Arrange
        List<TransactionEvent> transactions = new ArrayList<>();
        List<Alert> alerts = new ArrayList<>();

        // Act & Assert
        assertThrows(IndexOutOfBoundsException.class, () -> {
            multipleServiceTransaction.checkMultipleServiceTransactions(transactions, alerts, USER_ID);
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
        List<Alert> result = multipleServiceTransaction.checkMultipleServiceTransactions(transactions, alerts, USER_ID);

        // Assert
        assertEquals(0, result.size());
        verify(alertGenerator, never()).generateMultipleServiceAlert(anyString());
    }

    @Test
    void testThatAlertsAreAddedToAlertsList() {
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
        Alert mockAlert = Alert.builder()
                .userId(USER_ID)
                .alertName("MULTIPLE_SERVICE")
                .alertMessage("Multiple services detected")
                .alertTime(Instant.now().toString())
                .build();
        when(alertGenerator.generateMultipleServiceAlert(USER_ID)).thenReturn(mockAlert);

        // Act
        List<Alert> result = multipleServiceTransaction.checkMultipleServiceTransactions(transactions, alerts, USER_ID);

        // Assert
        assertEquals(1, result.size());
        assertEquals(1, alerts.size());
        assertTrue(alerts.contains(mockAlert));
        assertSame(result, alerts);
    }

    @Test
    void testServiceIDComparisonLogic() {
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
                        .serviceID("SERVICE_B")
                        .userID(USER_ID)
                        .amount(300.0)
                        .build(),
                TransactionEvent.builder()
                        .timestamp(baseTime.plus(3, ChronoUnit.MINUTES))
                        .serviceID("SERVICE_C")
                        .userID(USER_ID)
                        .amount(400.0)
                        .build(),
                TransactionEvent.builder()
                        .timestamp(baseTime.plus(4, ChronoUnit.MINUTES))
                        .serviceID("SERVICE_D")
                        .userID(USER_ID)
                        .amount(500.0)
                        .build()
        );
        List<Alert> alerts = new ArrayList<>();
        Alert mockAlert = Alert.builder()
                .userId(USER_ID)
                .alertName("MULTIPLE_SERVICE")
                .alertMessage("Multiple services detected")
                .alertTime(Instant.now().toString())
                .build();
        when(alertGenerator.generateMultipleServiceAlert(USER_ID)).thenReturn(mockAlert);

        // Act
        List<Alert> result = multipleServiceTransaction.checkMultipleServiceTransactions(transactions, alerts, USER_ID);

        // Assert
        // Same service (SERVICE_A) should not be counted as distinct
        // But SERVICE_B, C, D should be added, giving us 4 distinct services (A, B, C, D)
        assertEquals(1, result.size());
        verify(alertGenerator, times(1)).generateMultipleServiceAlert(USER_ID);
    }

    @Test
    void testDistinctServiceMapOperations() {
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
        Alert mockAlert = Alert.builder()
                .userId(USER_ID)
                .alertName("MULTIPLE_SERVICE")
                .alertMessage("Multiple services detected")
                .alertTime(Instant.now().toString())
                .build();
        when(alertGenerator.generateMultipleServiceAlert(USER_ID)).thenReturn(mockAlert);

        // Act
        List<Alert> result = multipleServiceTransaction.checkMultipleServiceTransactions(transactions, alerts, USER_ID);

        // Assert
        // All 5 services should be added to distinctServiceMap
        // Alert should be triggered when size > 3
        assertEquals(1, result.size());
        verify(alertGenerator, times(1)).generateMultipleServiceAlert(USER_ID);
    }

    @Test
    void testMultipleAlertsInSingleTransactionList() {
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
                        .build(),
                TransactionEvent.builder()
                        .timestamp(baseTime.plus(5, ChronoUnit.MINUTES))
                        .serviceID("SERVICE_F")
                        .userID(USER_ID)
                        .amount(600.0)
                        .build()
        );
        List<Alert> alerts = new ArrayList<>();
        Alert mockAlert = Alert.builder()
                .userId(USER_ID)
                .alertName("MULTIPLE_SERVICE")
                .alertMessage("Multiple services detected")
                .alertTime(Instant.now().toString())
                .build();
        when(alertGenerator.generateMultipleServiceAlert(USER_ID)).thenReturn(mockAlert);

        // Act
        List<Alert> result = multipleServiceTransaction.checkMultipleServiceTransactions(transactions, alerts, USER_ID);

        // Assert
        // Alert should be triggered multiple times as map size stays > 3
        assertTrue(result.size() >= 1);
    }

    @Test
    void testWindowResetWithMultipleResets() {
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
                        .timestamp(baseTime.plus(6, ChronoUnit.MINUTES)) // Reset
                        .serviceID("SERVICE_B")
                        .userID(USER_ID)
                        .amount(200.0)
                        .build(),
                TransactionEvent.builder()
                        .timestamp(baseTime.plus(7, ChronoUnit.MINUTES))
                        .serviceID("SERVICE_C")
                        .userID(USER_ID)
                        .amount(300.0)
                        .build(),
                TransactionEvent.builder()
                        .timestamp(baseTime.plus(13, ChronoUnit.MINUTES)) // Reset again
                        .serviceID("SERVICE_D")
                        .userID(USER_ID)
                        .amount(400.0)
                        .build(),
                TransactionEvent.builder()
                        .timestamp(baseTime.plus(14, ChronoUnit.MINUTES))
                        .serviceID("SERVICE_E")
                        .userID(USER_ID)
                        .amount(500.0)
                        .build()
        );
        List<Alert> alerts = new ArrayList<>();

        // Act
        List<Alert> result = multipleServiceTransaction.checkMultipleServiceTransactions(transactions, alerts, USER_ID);

        // Assert
        // Should not trigger alert as each window has < 4 distinct services
        assertEquals(0, result.size());
        verify(alertGenerator, never()).generateMultipleServiceAlert(anyString());
    }
}