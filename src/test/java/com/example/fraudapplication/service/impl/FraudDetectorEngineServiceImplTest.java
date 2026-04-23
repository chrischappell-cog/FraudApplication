package com.example.fraudapplication.service.impl;

import com.example.fraudapplication.domain.model.Alert;
import com.example.fraudapplication.domain.model.TransactionEvent;
import com.example.fraudapplication.service.HighTransactionAmountService;
import com.example.fraudapplication.service.MultipleServiceTransaction;
import com.example.fraudapplication.service.PingPongActivityService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class FraudDetectorEngineServiceImplTest {

    @Mock
    private HighTransactionAmountService highTransactionAmountService;

    @Mock
    private MultipleServiceTransaction multipleServiceTransaction;

    @Mock
    private PingPongActivityService pingPongActivityService;

    @InjectMocks
    private FraudDetectorEngineServiceImpl fraudDetectorEngineService;

    private List<TransactionEvent> testEvents;
    private Alert highTransactionAlert;
    private Alert pingPongAlert;
    private Alert multipleServiceAlert;

    @BeforeEach
    void setUp() {
        testEvents = new ArrayList<>();
        testEvents.add(TransactionEvent.builder()
                .timestamp(Instant.now())
                .amount(100.0)
                .userID("user1")
                .serviceID("serviceA")
                .build());
        testEvents.add(TransactionEvent.builder()
                .timestamp(Instant.now().plusSeconds(60))
                .amount(200.0)
                .userID("user2")
                .serviceID("serviceB")
                .build());
        testEvents.add(TransactionEvent.builder()
                .timestamp(Instant.now().plusSeconds(120))
                .amount(300.0)
                .userID("user1")
                .serviceID("serviceC")
                .build());

        highTransactionAlert = Alert.builder()
                .userId("user1")
                .alertName("HIGH_TRANSACTION")
                .alertMessage("High transaction detected")
                .alertTime(Instant.now().toString())
                .build();

        pingPongAlert = Alert.builder()
                .userId("user1")
                .alertName("PING_PONG")
                .alertMessage("Ping-pong activity detected")
                .alertTime(Instant.now().toString())
                .build();

        multipleServiceAlert = Alert.builder()
                .userId("user1")
                .alertName("MULTIPLE_SERVICE")
                .alertMessage("Multiple service transactions detected")
                .alertTime(Instant.now().toString())
                .build();
    }

    @Test
    void testCheckAllFraudActivities_WithMixedScenarios_AllThreeFraudTypes() {
        // Arrange
        List<Alert> highTransactionAlerts = List.of(highTransactionAlert);
        List<Alert> pingPongAlerts = List.of(pingPongAlert);
        List<Alert> multipleServiceAlerts = List.of(multipleServiceAlert);

        when(highTransactionAmountService.checkHighAmountTransactions(anyList(), anyList(), anyString()))
                .thenReturn(highTransactionAlerts);
        when(pingPongActivityService.checkPingPongActivity(anyList(), anyList(), anyString()))
                .thenReturn(pingPongAlerts);
        when(multipleServiceTransaction.checkMultipleServiceTransactions(anyList(), anyList(), anyString()))
                .thenReturn(multipleServiceAlerts);

        // Act
        List<Alert> result = fraudDetectorEngineService.checkAllFraudActivities(testEvents);

        // Assert
        assertNotNull(result);
        assertEquals(3, result.size());
        assertTrue(result.contains(highTransactionAlert));
        assertTrue(result.contains(pingPongAlert));
        assertTrue(result.contains(multipleServiceAlert));

        // Verify all three services were called for each user
        verify(highTransactionAmountService, times(2)).checkHighAmountTransactions(anyList(), anyList(), anyString());
        verify(pingPongActivityService, times(2)).checkPingPongActivity(anyList(), anyList(), anyString());
        verify(multipleServiceTransaction, times(2)).checkMultipleServiceTransactions(anyList(), anyList(), anyString());
    }

    @Test
    void testCheckAllFraudActivities_WithEmptyEventList() {
        // Arrange
        List<TransactionEvent> emptyEvents = new ArrayList<>();

        // Act
        List<Alert> result = fraudDetectorEngineService.checkAllFraudActivities(emptyEvents);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());

        // Verify no services were called
        verify(highTransactionAmountService, never()).checkHighAmountTransactions(anyList(), anyList(), anyString());
        verify(pingPongActivityService, never()).checkPingPongActivity(anyList(), anyList(), anyString());
        verify(multipleServiceTransaction, never()).checkMultipleServiceTransactions(anyList(), anyList(), anyString());
    }

    @Test
    void testCheckAllFraudActivities_WithSingleUser() {
        // Arrange
        List<TransactionEvent> singleUserEvents = new ArrayList<>();
        singleUserEvents.add(TransactionEvent.builder()
                .timestamp(Instant.now())
                .amount(100.0)
                .userID("user1")
                .serviceID("serviceA")
                .build());
        singleUserEvents.add(TransactionEvent.builder()
                .timestamp(Instant.now().plusSeconds(60))
                .amount(200.0)
                .userID("user1")
                .serviceID("serviceB")
                .build());

        List<Alert> alerts = List.of(highTransactionAlert);
        when(highTransactionAmountService.checkHighAmountTransactions(anyList(), anyList(), anyString()))
                .thenReturn(alerts);
        when(pingPongActivityService.checkPingPongActivity(anyList(), anyList(), anyString()))
                .thenReturn(new ArrayList<>());
        when(multipleServiceTransaction.checkMultipleServiceTransactions(anyList(), anyList(), anyString()))
                .thenReturn(new ArrayList<>());

        // Act
        List<Alert> result = fraudDetectorEngineService.checkAllFraudActivities(singleUserEvents);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());

        // Verify services were called only once for the single user
        verify(highTransactionAmountService, times(1)).checkHighAmountTransactions(anyList(), anyList(), eq("user1"));
        verify(pingPongActivityService, times(1)).checkPingPongActivity(anyList(), anyList(), eq("user1"));
        verify(multipleServiceTransaction, times(1)).checkMultipleServiceTransactions(anyList(), anyList(), eq("user1"));
    }

    @Test
    void testCheckAllFraudActivities_WithMultipleUsers() {
        // Arrange
        List<TransactionEvent> multiUserEvents = new ArrayList<>();
        multiUserEvents.add(TransactionEvent.builder()
                .timestamp(Instant.now())
                .amount(100.0)
                .userID("user1")
                .serviceID("serviceA")
                .build());
        multiUserEvents.add(TransactionEvent.builder()
                .timestamp(Instant.now().plusSeconds(60))
                .amount(200.0)
                .userID("user2")
                .serviceID("serviceB")
                .build());
        multiUserEvents.add(TransactionEvent.builder()
                .timestamp(Instant.now().plusSeconds(120))
                .amount(300.0)
                .userID("user3")
                .serviceID("serviceC")
                .build());

        when(highTransactionAmountService.checkHighAmountTransactions(anyList(), anyList(), anyString()))
                .thenReturn(new ArrayList<>());
        when(pingPongActivityService.checkPingPongActivity(anyList(), anyList(), anyString()))
                .thenReturn(new ArrayList<>());
        when(multipleServiceTransaction.checkMultipleServiceTransactions(anyList(), anyList(), anyString()))
                .thenReturn(new ArrayList<>());

        // Act
        List<Alert> result = fraudDetectorEngineService.checkAllFraudActivities(multiUserEvents);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());

        // Verify services were called for each user
        verify(highTransactionAmountService, times(3)).checkHighAmountTransactions(anyList(), anyList(), anyString());
        verify(pingPongActivityService, times(3)).checkPingPongActivity(anyList(), anyList(), anyString());
        verify(multipleServiceTransaction, times(3)).checkMultipleServiceTransactions(anyList(), anyList(), anyString());

        // Verify each user was processed
        verify(highTransactionAmountService).checkHighAmountTransactions(anyList(), anyList(), eq("user1"));
        verify(highTransactionAmountService).checkHighAmountTransactions(anyList(), anyList(), eq("user2"));
        verify(highTransactionAmountService).checkHighAmountTransactions(anyList(), anyList(), eq("user3"));
    }

    @Test
    void testCheckHighTransactionFraud_VerifyOnlyHighAmountChecksRun() {
        // Arrange
        List<Alert> alerts = List.of(highTransactionAlert);
        when(highTransactionAmountService.checkHighAmountTransactions(anyList(), anyList(), anyString()))
                .thenReturn(alerts);

        // Act
        List<Alert> result = fraudDetectorEngineService.checkHighTransactionFraud(testEvents);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.contains(highTransactionAlert));

        // Verify only high transaction service was called
        verify(highTransactionAmountService, times(2)).checkHighAmountTransactions(anyList(), anyList(), anyString());
        verify(pingPongActivityService, never()).checkPingPongActivity(anyList(), anyList(), anyString());
        verify(multipleServiceTransaction, never()).checkMultipleServiceTransactions(anyList(), anyList(), anyString());
    }

    @Test
    void testCheckPingPongFraud_VerifyOnlyPingPongChecksRun() {
        // Arrange
        List<Alert> alerts = List.of(pingPongAlert);
        when(pingPongActivityService.checkPingPongActivity(anyList(), anyList(), anyString()))
                .thenReturn(alerts);

        // Act
        List<Alert> result = fraudDetectorEngineService.checkPingPongFraud(testEvents);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.contains(pingPongAlert));

        // Verify only ping-pong service was called
        verify(pingPongActivityService, times(2)).checkPingPongActivity(anyList(), anyList(), anyString());
        verify(highTransactionAmountService, never()).checkHighAmountTransactions(anyList(), anyList(), anyString());
        verify(multipleServiceTransaction, never()).checkMultipleServiceTransactions(anyList(), anyList(), anyString());
    }

    @Test
    void testCheckMultipleServiceFraud_VerifyOnlyMultipleServiceChecksRun() {
        // Arrange
        List<Alert> alerts = List.of(multipleServiceAlert);
        when(multipleServiceTransaction.checkMultipleServiceTransactions(anyList(), anyList(), anyString()))
                .thenReturn(alerts);

        // Act
        List<Alert> result = fraudDetectorEngineService.checkMultipleServiceFraud(testEvents);

        // Assert
        assertNotNull(result);
        assertEquals(1, result.size());
        assertTrue(result.contains(multipleServiceAlert));

        // Verify only multiple service transaction service was called
        verify(multipleServiceTransaction, times(2)).checkMultipleServiceTransactions(anyList(), anyList(), anyString());
        verify(highTransactionAmountService, never()).checkHighAmountTransactions(anyList(), anyList(), anyString());
        verify(pingPongActivityService, never()).checkPingPongActivity(anyList(), anyList(), anyString());
    }

    @Test
    void testUserTransactionTracking_TransactionsStoredInMap() {
        // Arrange
        when(highTransactionAmountService.checkHighAmountTransactions(anyList(), anyList(), anyString()))
                .thenReturn(new ArrayList<>());
        when(pingPongActivityService.checkPingPongActivity(anyList(), anyList(), anyString()))
                .thenReturn(new ArrayList<>());
        when(multipleServiceTransaction.checkMultipleServiceTransactions(anyList(), anyList(), anyString()))
                .thenReturn(new ArrayList<>());

        // Act
        fraudDetectorEngineService.checkAllFraudActivities(testEvents);

        // Assert - We can't directly access the fraudDetectorEngine field, but we can verify
        // that the services were called with the correct filtered events
        verify(highTransactionAmountService).checkHighAmountTransactions(
                argThat(events -> events.size() == 2 && events.stream().allMatch(e -> "user1".equals(e.getUserID()))),
                anyList(),
                eq("user1"));
        verify(highTransactionAmountService).checkHighAmountTransactions(
                argThat(events -> events.size() == 1 && "user2".equals(events.get(0).getUserID())),
                anyList(),
                eq("user2"));
    }

    @Test
    void testTransactionsAggregatedPerUser() {
        // Arrange
        List<TransactionEvent> eventsWithSameUser = new ArrayList<>();
        eventsWithSameUser.add(TransactionEvent.builder()
                .timestamp(Instant.now())
                .amount(100.0)
                .userID("user1")
                .serviceID("serviceA")
                .build());
        eventsWithSameUser.add(TransactionEvent.builder()
                .timestamp(Instant.now().plusSeconds(60))
                .amount(200.0)
                .userID("user1")
                .serviceID("serviceB")
                .build());
        eventsWithSameUser.add(TransactionEvent.builder()
                .timestamp(Instant.now().plusSeconds(120))
                .amount(300.0)
                .userID("user1")
                .serviceID("serviceC")
                .build());

        when(highTransactionAmountService.checkHighAmountTransactions(anyList(), anyList(), anyString()))
                .thenReturn(new ArrayList<>());
        when(pingPongActivityService.checkPingPongActivity(anyList(), anyList(), anyString()))
                .thenReturn(new ArrayList<>());
        when(multipleServiceTransaction.checkMultipleServiceTransactions(anyList(), anyList(), anyString()))
                .thenReturn(new ArrayList<>());

        // Act
        fraudDetectorEngineService.checkAllFraudActivities(eventsWithSameUser);

        // Assert - Verify that all events for user1 were passed together
        verify(highTransactionAmountService).checkHighAmountTransactions(
                argThat(events -> events.size() == 3 && events.stream().allMatch(e -> "user1".equals(e.getUserID()))),
                anyList(),
                eq("user1"));

        // Verify service was called only once for the single user
        verify(highTransactionAmountService, times(1)).checkHighAmountTransactions(anyList(), anyList(), anyString());
    }

    @Test
    void testEventsForSameUserAcrossMultipleCalls() {
        // Arrange
        List<TransactionEvent> firstCallEvents = new ArrayList<>();
        firstCallEvents.add(TransactionEvent.builder()
                .timestamp(Instant.now())
                .amount(100.0)
                .userID("user1")
                .serviceID("serviceA")
                .build());

        List<TransactionEvent> secondCallEvents = new ArrayList<>();
        secondCallEvents.add(TransactionEvent.builder()
                .timestamp(Instant.now().plusSeconds(60))
                .amount(200.0)
                .userID("user1")
                .serviceID("serviceB")
                .build());

        when(highTransactionAmountService.checkHighAmountTransactions(anyList(), anyList(), anyString()))
                .thenReturn(new ArrayList<>());
        when(pingPongActivityService.checkPingPongActivity(anyList(), anyList(), anyString()))
                .thenReturn(new ArrayList<>());
        when(multipleServiceTransaction.checkMultipleServiceTransactions(anyList(), anyList(), anyString()))
                .thenReturn(new ArrayList<>());

        // Act - First call
        fraudDetectorEngineService.checkAllFraudActivities(firstCallEvents);

        // Act - Second call with same user
        fraudDetectorEngineService.checkAllFraudActivities(secondCallEvents);

        // Assert - Both calls should process the user
        verify(highTransactionAmountService, times(2)).checkHighAmountTransactions(anyList(), anyList(), eq("user1"));
    }

    @Test
    void testAlertAggregationFromAllServices() {
        // Arrange
        List<Alert> highTransactionAlerts = List.of(highTransactionAlert);
        List<Alert> pingPongAlerts = List.of(pingPongAlert);
        List<Alert> multipleServiceAlerts = List.of(multipleServiceAlert);

        when(highTransactionAmountService.checkHighAmountTransactions(anyList(), anyList(), anyString()))
                .thenReturn(highTransactionAlerts);
        when(pingPongActivityService.checkPingPongActivity(anyList(), anyList(), anyString()))
                .thenReturn(pingPongAlerts);
        when(multipleServiceTransaction.checkMultipleServiceTransactions(anyList(), anyList(), anyString()))
                .thenReturn(multipleServiceAlerts);

        // Act
        List<Alert> result = fraudDetectorEngineService.checkAllFraudActivities(testEvents);

        // Assert
        assertNotNull(result);
        assertEquals(3, result.size());
        assertTrue(result.containsAll(List.of(highTransactionAlert, pingPongAlert, multipleServiceAlert)));
    }

    @Test
    void testDistinctUserIDsExtractionLogic() {
        // Arrange
        List<TransactionEvent> eventsWithDuplicateUsers = new ArrayList<>();
        eventsWithDuplicateUsers.add(TransactionEvent.builder()
                .timestamp(Instant.now())
                .amount(100.0)
                .userID("user1")
                .serviceID("serviceA")
                .build());
        eventsWithDuplicateUsers.add(TransactionEvent.builder()
                .timestamp(Instant.now().plusSeconds(60))
                .amount(200.0)
                .userID("user1")
                .serviceID("serviceB")
                .build());
        eventsWithDuplicateUsers.add(TransactionEvent.builder()
                .timestamp(Instant.now().plusSeconds(120))
                .amount(300.0)
                .userID("user2")
                .serviceID("serviceC")
                .build());
        eventsWithDuplicateUsers.add(TransactionEvent.builder()
                .timestamp(Instant.now().plusSeconds(180))
                .amount(400.0)
                .userID("user2")
                .serviceID("serviceD")
                .build());
        eventsWithDuplicateUsers.add(TransactionEvent.builder()
                .timestamp(Instant.now().plusSeconds(240))
                .amount(500.0)
                .userID("user1")
                .serviceID("serviceE")
                .build());

        when(highTransactionAmountService.checkHighAmountTransactions(anyList(), anyList(), anyString()))
                .thenReturn(new ArrayList<>());
        when(pingPongActivityService.checkPingPongActivity(anyList(), anyList(), anyString()))
                .thenReturn(new ArrayList<>());
        when(multipleServiceTransaction.checkMultipleServiceTransactions(anyList(), anyList(), anyString()))
                .thenReturn(new ArrayList<>());

        // Act
        fraudDetectorEngineService.checkAllFraudActivities(eventsWithDuplicateUsers);

        // Assert - Verify that services were called exactly twice (once for each distinct user)
        verify(highTransactionAmountService, times(2)).checkHighAmountTransactions(anyList(), anyList(), anyString());
        verify(pingPongActivityService, times(2)).checkPingPongActivity(anyList(), anyList(), anyString());
        verify(multipleServiceTransaction, times(2)).checkMultipleServiceTransactions(anyList(), anyList(), anyString());

        // Verify each distinct user was processed
        verify(highTransactionAmountService).checkHighAmountTransactions(anyList(), anyList(), eq("user1"));
        verify(highTransactionAmountService).checkHighAmountTransactions(anyList(), anyList(), eq("user2"));
    }

    @Test
    void testCheckHighTransactionFraud_WithEmptyEvents() {
        // Arrange
        List<TransactionEvent> emptyEvents = new ArrayList<>();

        // Act
        List<Alert> result = fraudDetectorEngineService.checkHighTransactionFraud(emptyEvents);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(highTransactionAmountService, never()).checkHighAmountTransactions(anyList(), anyList(), anyString());
    }

    @Test
    void testCheckPingPongFraud_WithEmptyEvents() {
        // Arrange
        List<TransactionEvent> emptyEvents = new ArrayList<>();

        // Act
        List<Alert> result = fraudDetectorEngineService.checkPingPongFraud(emptyEvents);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(pingPongActivityService, never()).checkPingPongActivity(anyList(), anyList(), anyString());
    }

    @Test
    void testCheckMultipleServiceFraud_WithEmptyEvents() {
        // Arrange
        List<TransactionEvent> emptyEvents = new ArrayList<>();

        // Act
        List<Alert> result = fraudDetectorEngineService.checkMultipleServiceFraud(emptyEvents);

        // Assert
        assertNotNull(result);
        assertTrue(result.isEmpty());
        verify(multipleServiceTransaction, never()).checkMultipleServiceTransactions(anyList(), anyList(), anyString());
    }

    @Test
    void testCheckAllFraudActivities_WithNullAlertsFromServices() {
        // Arrange
        when(highTransactionAmountService.checkHighAmountTransactions(anyList(), anyList(), anyString()))
                .thenReturn(null);
        when(pingPongActivityService.checkPingPongActivity(anyList(), anyList(), anyString()))
                .thenReturn(null);
        when(multipleServiceTransaction.checkMultipleServiceTransactions(anyList(), anyList(), anyString()))
                .thenReturn(null);

        // Act
        List<Alert> result = fraudDetectorEngineService.checkAllFraudActivities(testEvents);

        // Assert
        assertNotNull(result);
        // The method adds the result of service calls to the alerts list
        // If services return null, it might cause issues or add null to the list
    }

    @Test
    void testCheckAllFraudActivities_WithMultipleAlertsFromSingleService() {
        // Arrange
        Alert alert1 = Alert.builder()
                .userId("user1")
                .alertName("HIGH_TRANSACTION_1")
                .alertMessage("High transaction 1")
                .alertTime(Instant.now().toString())
                .build();
        Alert alert2 = Alert.builder()
                .userId("user1")
                .alertName("HIGH_TRANSACTION_2")
                .alertMessage("High transaction 2")
                .alertTime(Instant.now().toString())
                .build();

        List<Alert> multipleAlerts = List.of(alert1, alert2);
        when(highTransactionAmountService.checkHighAmountTransactions(anyList(), anyList(), anyString()))
                .thenReturn(multipleAlerts);
        when(pingPongActivityService.checkPingPongActivity(anyList(), anyList(), anyString()))
                .thenReturn(new ArrayList<>());
        when(multipleServiceTransaction.checkMultipleServiceTransactions(anyList(), anyList(), anyString()))
                .thenReturn(new ArrayList<>());

        // Act
        List<Alert> result = fraudDetectorEngineService.checkAllFraudActivities(testEvents);

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.contains(alert1));
        assertTrue(result.contains(alert2));
    }

    @Test
    void testCheckHighTransactionFraud_AggregatesAlertsFromMultipleUsers() {
        // Arrange
        Alert user1Alert = Alert.builder()
                .userId("user1")
                .alertName("HIGH_TRANSACTION")
                .alertMessage("High transaction for user1")
                .alertTime(Instant.now().toString())
                .build();
        Alert user2Alert = Alert.builder()
                .userId("user2")
                .alertName("HIGH_TRANSACTION")
                .alertMessage("High transaction for user2")
                .alertTime(Instant.now().toString())
                .build();

        when(highTransactionAmountService.checkHighAmountTransactions(anyList(), anyList(), eq("user1")))
                .thenReturn(List.of(user1Alert));
        when(highTransactionAmountService.checkHighAmountTransactions(anyList(), anyList(), eq("user2")))
                .thenReturn(List.of(user2Alert));

        // Act
        List<Alert> result = fraudDetectorEngineService.checkHighTransactionFraud(testEvents);

        // Assert
        assertNotNull(result);
        assertEquals(2, result.size());
        assertTrue(result.contains(user1Alert));
        assertTrue(result.contains(user2Alert));
    }
}