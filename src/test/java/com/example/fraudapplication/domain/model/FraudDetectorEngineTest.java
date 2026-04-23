package com.example.fraudapplication.domain.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.time.Instant;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("FraudDetectorEngine Model Tests")
class FraudDetectorEngineTest {

    @Test
    @DisplayName("Test constructor and initialization")
    void testConstructorAndInitialization() {
        // When
        FraudDetectorEngine engine = new FraudDetectorEngine();

        // Then
        assertNotNull(engine);
        assertNotNull(engine.getUserTransactions());
        assertNotNull(engine.getAlerts());
        assertTrue(engine.getUserTransactions().isEmpty());
        assertTrue(engine.getAlerts().isEmpty());
    }

    @Test
    @DisplayName("Test with empty state")
    void testWithEmptyState() {
        // Given
        FraudDetectorEngine engine = new FraudDetectorEngine();

        // When & Then
        assertNotNull(engine.getUserTransactions());
        assertNotNull(engine.getAlerts());
        assertEquals(0, engine.getUserTransactions().size());
        assertEquals(0, engine.getAlerts().size());
        assertTrue(engine.getUserTransactions().isEmpty());
        assertTrue(engine.getAlerts().isEmpty());
    }

    @Test
    @DisplayName("Test userTransactions map operations - add transaction")
    void testUserTransactionsMapOperationsAddTransaction() {
        // Given
        FraudDetectorEngine engine = new FraudDetectorEngine();
        String userId = "user123";
        TransactionEvent event = TransactionEvent.builder()
                .timestamp(Instant.now())
                .amount(1500.50)
                .userID(userId)
                .serviceID("service456")
                .build();

        // When
        List<TransactionEvent> transactions = new ArrayList<>();
        transactions.add(event);
        engine.getUserTransactions().put(userId, transactions);

        // Then
        assertFalse(engine.getUserTransactions().isEmpty());
        assertEquals(1, engine.getUserTransactions().size());
        assertTrue(engine.getUserTransactions().containsKey(userId));
        assertEquals(1, engine.getUserTransactions().get(userId).size());
        assertEquals(event, engine.getUserTransactions().get(userId).get(0));
    }

    @Test
    @DisplayName("Test userTransactions map operations - add multiple transactions for same user")
    void testUserTransactionsMapOperationsAddMultipleTransactionsSameUser() {
        // Given
        FraudDetectorEngine engine = new FraudDetectorEngine();
        String userId = "user123";
        TransactionEvent event1 = TransactionEvent.builder()
                .timestamp(Instant.now())
                .amount(1000.0)
                .userID(userId)
                .serviceID("service1")
                .build();
        TransactionEvent event2 = TransactionEvent.builder()
                .timestamp(Instant.now().plusSeconds(60))
                .amount(2000.0)
                .userID(userId)
                .serviceID("service2")
                .build();
        TransactionEvent event3 = TransactionEvent.builder()
                .timestamp(Instant.now().plusSeconds(120))
                .amount(3000.0)
                .userID(userId)
                .serviceID("service3")
                .build();

        // When
        List<TransactionEvent> transactions = new ArrayList<>();
        transactions.add(event1);
        transactions.add(event2);
        transactions.add(event3);
        engine.getUserTransactions().put(userId, transactions);

        // Then
        assertEquals(1, engine.getUserTransactions().size());
        assertEquals(3, engine.getUserTransactions().get(userId).size());
        assertEquals(event1, engine.getUserTransactions().get(userId).get(0));
        assertEquals(event2, engine.getUserTransactions().get(userId).get(1));
        assertEquals(event3, engine.getUserTransactions().get(userId).get(2));
    }

    @Test
    @DisplayName("Test userTransactions map operations - add transactions for multiple users")
    void testUserTransactionsMapOperationsAddTransactionsMultipleUsers() {
        // Given
        FraudDetectorEngine engine = new FraudDetectorEngine();
        String userId1 = "user123";
        String userId2 = "user456";
        String userId3 = "user789";

        TransactionEvent event1 = TransactionEvent.builder()
                .timestamp(Instant.now())
                .amount(1000.0)
                .userID(userId1)
                .serviceID("service1")
                .build();

        TransactionEvent event2 = TransactionEvent.builder()
                .timestamp(Instant.now())
                .amount(2000.0)
                .userID(userId2)
                .serviceID("service2")
                .build();

        TransactionEvent event3 = TransactionEvent.builder()
                .timestamp(Instant.now())
                .amount(3000.0)
                .userID(userId3)
                .serviceID("service3")
                .build();

        // When
        engine.getUserTransactions().put(userId1, List.of(event1));
        engine.getUserTransactions().put(userId2, List.of(event2));
        engine.getUserTransactions().put(userId3, List.of(event3));

        // Then
        assertEquals(3, engine.getUserTransactions().size());
        assertTrue(engine.getUserTransactions().containsKey(userId1));
        assertTrue(engine.getUserTransactions().containsKey(userId2));
        assertTrue(engine.getUserTransactions().containsKey(userId3));
        assertEquals(1, engine.getUserTransactions().get(userId1).size());
        assertEquals(1, engine.getUserTransactions().get(userId2).size());
        assertEquals(1, engine.getUserTransactions().get(userId3).size());
    }

    @Test
    @DisplayName("Test userTransactions map operations - remove user")
    void testUserTransactionsMapOperationsRemoveUser() {
        // Given
        FraudDetectorEngine engine = new FraudDetectorEngine();
        String userId = "user123";
        TransactionEvent event = TransactionEvent.builder()
                .timestamp(Instant.now())
                .amount(1500.50)
                .userID(userId)
                .serviceID("service456")
                .build();
        engine.getUserTransactions().put(userId, List.of(event));

        // When
        engine.getUserTransactions().remove(userId);

        // Then
        assertEquals(0, engine.getUserTransactions().size());
        assertFalse(engine.getUserTransactions().containsKey(userId));
    }

    @Test
    @DisplayName("Test userTransactions map operations - clear all")
    void testUserTransactionsMapOperationsClearAll() {
        // Given
        FraudDetectorEngine engine = new FraudDetectorEngine();
        engine.getUserTransactions().put("user1", List.of(
            TransactionEvent.builder().timestamp(Instant.now()).amount(1000.0).userID("user1").serviceID("service1").build()
        ));
        engine.getUserTransactions().put("user2", List.of(
            TransactionEvent.builder().timestamp(Instant.now()).amount(2000.0).userID("user2").serviceID("service2").build()
        ));

        // When
        engine.getUserTransactions().clear();

        // Then
        assertEquals(0, engine.getUserTransactions().size());
        assertTrue(engine.getUserTransactions().isEmpty());
    }

    @Test
    @DisplayName("Test userTransactions map operations - get non-existent user")
    void testUserTransactionsMapOperationsGetNonExistentUser() {
        // Given
        FraudDetectorEngine engine = new FraudDetectorEngine();

        // When
        List<TransactionEvent> transactions = engine.getUserTransactions().get("nonExistentUser");

        // Then
        assertNull(transactions);
    }

    @Test
    @DisplayName("Test userTransactions map operations - containsKey")
    void testUserTransactionsMapOperationsContainsKey() {
        // Given
        FraudDetectorEngine engine = new FraudDetectorEngine();
        String userId = "user123";
        engine.getUserTransactions().put(userId, List.of(
            TransactionEvent.builder().timestamp(Instant.now()).amount(1000.0).userID(userId).serviceID("service1").build()
        ));

        // When & Then
        assertTrue(engine.getUserTransactions().containsKey(userId));
        assertFalse(engine.getUserTransactions().containsKey("nonExistentUser"));
    }

    @Test
    @DisplayName("Test userTransactions map operations - keySet")
    void testUserTransactionsMapOperationsKeySet() {
        // Given
        FraudDetectorEngine engine = new FraudDetectorEngine();
        engine.getUserTransactions().put("user1", List.of(
            TransactionEvent.builder().timestamp(Instant.now()).amount(1000.0).userID("user1").serviceID("service1").build()
        ));
        engine.getUserTransactions().put("user2", List.of(
            TransactionEvent.builder().timestamp(Instant.now()).amount(2000.0).userID("user2").serviceID("service2").build()
        ));

        // When
        var keySet = engine.getUserTransactions().keySet();

        // Then
        assertEquals(2, keySet.size());
        assertTrue(keySet.contains("user1"));
        assertTrue(keySet.contains("user2"));
    }

    @Test
    @DisplayName("Test userTransactions map operations - values")
    void testUserTransactionsMapOperationsValues() {
        // Given
        FraudDetectorEngine engine = new FraudDetectorEngine();
        List<TransactionEvent> transactions1 = List.of(
            TransactionEvent.builder().timestamp(Instant.now()).amount(1000.0).userID("user1").serviceID("service1").build()
        );
        List<TransactionEvent> transactions2 = List.of(
            TransactionEvent.builder().timestamp(Instant.now()).amount(2000.0).userID("user2").serviceID("service2").build()
        );
        engine.getUserTransactions().put("user1", transactions1);
        engine.getUserTransactions().put("user2", transactions2);

        // When
        var values = engine.getUserTransactions().values();

        // Then
        assertEquals(2, values.size());
        assertTrue(values.contains(transactions1));
        assertTrue(values.contains(transactions2));
    }

    @Test
    @DisplayName("Test userTransactions map operations - entrySet")
    void testUserTransactionsMapOperationsEntrySet() {
        // Given
        FraudDetectorEngine engine = new FraudDetectorEngine();
        String userId = "user123";
        List<TransactionEvent> transactions = List.of(
            TransactionEvent.builder().timestamp(Instant.now()).amount(1000.0).userID(userId).serviceID("service1").build()
        );
        engine.getUserTransactions().put(userId, transactions);

        // When
        var entrySet = engine.getUserTransactions().entrySet();

        // Then
        assertEquals(1, entrySet.size());
        var entry = entrySet.iterator().next();
        assertEquals(userId, entry.getKey());
        assertEquals(transactions, entry.getValue());
    }

    @Test
    @DisplayName("Test userTransactions map operations - putAll")
    void testUserTransactionsMapOperationsPutAll() {
        // Given
        FraudDetectorEngine engine = new FraudDetectorEngine();
        Map<String, List<TransactionEvent>> additionalTransactions = new HashMap<>();
        additionalTransactions.put("user1", List.of(
            TransactionEvent.builder().timestamp(Instant.now()).amount(1000.0).userID("user1").serviceID("service1").build()
        ));
        additionalTransactions.put("user2", List.of(
            TransactionEvent.builder().timestamp(Instant.now()).amount(2000.0).userID("user2").serviceID("service2").build()
        ));

        // When
        engine.getUserTransactions().putAll(additionalTransactions);

        // Then
        assertEquals(2, engine.getUserTransactions().size());
        assertTrue(engine.getUserTransactions().containsKey("user1"));
        assertTrue(engine.getUserTransactions().containsKey("user2"));
    }

    @Test
    @DisplayName("Test userTransactions map operations - putIfAbsent")
    void testUserTransactionsMapOperationsPutIfAbsent() {
        // Given
        FraudDetectorEngine engine = new FraudDetectorEngine();
        String userId = "user123";
        List<TransactionEvent> transactions1 = List.of(
            TransactionEvent.builder().timestamp(Instant.now()).amount(1000.0).userID(userId).serviceID("service1").build()
        );
        List<TransactionEvent> transactions2 = List.of(
            TransactionEvent.builder().timestamp(Instant.now()).amount(2000.0).userID(userId).serviceID("service2").build()
        );

        // When
        engine.getUserTransactions().putIfAbsent(userId, transactions1);
        List<TransactionEvent> result = engine.getUserTransactions().putIfAbsent(userId, transactions2);

        // Then
        assertEquals(transactions1, result);
        assertEquals(transactions1, engine.getUserTransactions().get(userId));
        assertNotEquals(transactions2, engine.getUserTransactions().get(userId));
    }

    @Test
    @DisplayName("Test alerts list operations - add alert")
    void testAlertsListOperationsAddAlert() {
        // Given
        FraudDetectorEngine engine = new FraudDetectorEngine();
        Alert alert = Alert.builder()
                .userId("user123")
                .alertName("High Transaction Alert")
                .alertMessage("Transaction amount is 5x above the user's average in the last 24 hours")
                .alertTime("2024-04-23 10:30:45 AM")
                .build();

        // When
        engine.getAlerts().add(alert);

        // Then
        assertFalse(engine.getAlerts().isEmpty());
        assertEquals(1, engine.getAlerts().size());
        assertEquals(alert, engine.getAlerts().get(0));
    }

    @Test
    @DisplayName("Test alerts list operations - add multiple alerts")
    void testAlertsListOperationsAddMultipleAlerts() {
        // Given
        FraudDetectorEngine engine = new FraudDetectorEngine();
        Alert alert1 = Alert.builder()
                .userId("user123")
                .alertName("High Transaction Alert")
                .alertMessage("Message 1")
                .alertTime("2024-04-23 10:30:45 AM")
                .build();
        Alert alert2 = Alert.builder()
                .userId("user456")
                .alertName("Multiple Service Alert")
                .alertMessage("Message 2")
                .alertTime("2024-04-23 11:30:45 AM")
                .build();
        Alert alert3 = Alert.builder()
                .userId("user789")
                .alertName("Ping-Pong Activity Alert")
                .alertMessage("Message 3")
                .alertTime("2024-04-23 12:30:45 PM")
                .build();

        // When
        engine.getAlerts().add(alert1);
        engine.getAlerts().add(alert2);
        engine.getAlerts().add(alert3);

        // Then
        assertEquals(3, engine.getAlerts().size());
        assertEquals(alert1, engine.getAlerts().get(0));
        assertEquals(alert2, engine.getAlerts().get(1));
        assertEquals(alert3, engine.getAlerts().get(2));
    }

    @Test
    @DisplayName("Test alerts list operations - remove alert")
    void testAlertsListOperationsRemoveAlert() {
        // Given
        FraudDetectorEngine engine = new FraudDetectorEngine();
        Alert alert = Alert.builder()
                .userId("user123")
                .alertName("High Transaction Alert")
                .alertMessage("Message 1")
                .alertTime("2024-04-23 10:30:45 AM")
                .build();
        engine.getAlerts().add(alert);

        // When
        engine.getAlerts().remove(alert);

        // Then
        assertEquals(0, engine.getAlerts().size());
        assertTrue(engine.getAlerts().isEmpty());
    }

    @Test
    @DisplayName("Test alerts list operations - clear all")
    void testAlertsListOperationsClearAll() {
        // Given
        FraudDetectorEngine engine = new FraudDetectorEngine();
        engine.getAlerts().add(Alert.builder().userId("user1").alertName("Alert1").alertMessage("Message1").alertTime("Time1").build());
        engine.getAlerts().add(Alert.builder().userId("user2").alertName("Alert2").alertMessage("Message2").alertTime("Time2").build());

        // When
        engine.getAlerts().clear();

        // Then
        assertEquals(0, engine.getAlerts().size());
        assertTrue(engine.getAlerts().isEmpty());
    }

    @Test
    @DisplayName("Test alerts list operations - get by index")
    void testAlertsListOperationsGetByIndex() {
        // Given
        FraudDetectorEngine engine = new FraudDetectorEngine();
        Alert alert1 = Alert.builder().userId("user1").alertName("Alert1").alertMessage("Message1").alertTime("Time1").build();
        Alert alert2 = Alert.builder().userId("user2").alertName("Alert2").alertMessage("Message2").alertTime("Time2").build();
        engine.getAlerts().add(alert1);
        engine.getAlerts().add(alert2);

        // When & Then
        assertEquals(alert1, engine.getAlerts().get(0));
        assertEquals(alert2, engine.getAlerts().get(1));
    }

    @Test
    @DisplayName("Test alerts list operations - size")
    void testAlertsListOperationsSize() {
        // Given
        FraudDetectorEngine engine = new FraudDetectorEngine();

        // When & Then
        assertEquals(0, engine.getAlerts().size());

        engine.getAlerts().add(Alert.builder().userId("user1").alertName("Alert1").alertMessage("Message1").alertTime("Time1").build());
        assertEquals(1, engine.getAlerts().size());

        engine.getAlerts().add(Alert.builder().userId("user2").alertName("Alert2").alertMessage("Message2").alertTime("Time2").build());
        assertEquals(2, engine.getAlerts().size());
    }

    @Test
    @DisplayName("Test alerts list operations - isEmpty")
    void testAlertsListOperationsIsEmpty() {
        // Given
        FraudDetectorEngine engine = new FraudDetectorEngine();

        // When & Then
        assertTrue(engine.getAlerts().isEmpty());

        engine.getAlerts().add(Alert.builder().userId("user1").alertName("Alert1").alertMessage("Message1").alertTime("Time1").build());
        assertFalse(engine.getAlerts().isEmpty());
    }

    @Test
    @DisplayName("Test alerts list operations - contains")
    void testAlertsListOperationsContains() {
        // Given
        FraudDetectorEngine engine = new FraudDetectorEngine();
        Alert alert = Alert.builder().userId("user1").alertName("Alert1").alertMessage("Message1").alertTime("Time1").build();
        engine.getAlerts().add(alert);

        // When & Then
        assertTrue(engine.getAlerts().contains(alert));
        assertFalse(engine.getAlerts().contains(Alert.builder().userId("user2").alertName("Alert2").alertMessage("Message2").alertTime("Time2").build()));
    }

    @Test
    @DisplayName("Test alerts list operations - addAll")
    void testAlertsListOperationsAddAll() {
        // Given
        FraudDetectorEngine engine = new FraudDetectorEngine();
        List<Alert> additionalAlerts = List.of(
            Alert.builder().userId("user1").alertName("Alert1").alertMessage("Message1").alertTime("Time1").build(),
            Alert.builder().userId("user2").alertName("Alert2").alertMessage("Message2").alertTime("Time2").build()
        );

        // When
        engine.getAlerts().addAll(additionalAlerts);

        // Then
        assertEquals(2, engine.getAlerts().size());
        assertTrue(engine.getAlerts().containsAll(additionalAlerts));
    }

    @Test
    @DisplayName("Test alerts list operations - set at index")
    void testAlertsListOperationsSetAtIndex() {
        // Given
        FraudDetectorEngine engine = new FraudDetectorEngine();
        Alert alert1 = Alert.builder().userId("user1").alertName("Alert1").alertMessage("Message1").alertTime("Time1").build();
        Alert alert2 = Alert.builder().userId("user2").alertName("Alert2").alertMessage("Message2").alertTime("Time2").build();
        engine.getAlerts().add(alert1);

        // When
        Alert replaced = engine.getAlerts().set(0, alert2);

        // Then
        assertEquals(alert1, replaced);
        assertEquals(alert2, engine.getAlerts().get(0));
        assertEquals(1, engine.getAlerts().size());
    }

    @Test
    @DisplayName("Test alerts list operations - remove by index")
    void testAlertsListOperationsRemoveByIndex() {
        // Given
        FraudDetectorEngine engine = new FraudDetectorEngine();
        Alert alert1 = Alert.builder().userId("user1").alertName("Alert1").alertMessage("Message1").alertTime("Time1").build();
        Alert alert2 = Alert.builder().userId("user2").alertName("Alert2").alertMessage("Message2").alertTime("Time2").build();
        engine.getAlerts().add(alert1);
        engine.getAlerts().add(alert2);

        // When
        Alert removed = engine.getAlerts().remove(0);

        // Then
        assertEquals(alert1, removed);
        assertEquals(1, engine.getAlerts().size());
        assertEquals(alert2, engine.getAlerts().get(0));
    }

    @Test
    @DisplayName("Test alerts list operations - iterator")
    void testAlertsListOperationsIterator() {
        // Given
        FraudDetectorEngine engine = new FraudDetectorEngine();
        Alert alert1 = Alert.builder().userId("user1").alertName("Alert1").alertMessage("Message1").alertTime("Time1").build();
        Alert alert2 = Alert.builder().userId("user2").alertName("Alert2").alertMessage("Message2").alertTime("Time2").build();
        engine.getAlerts().add(alert1);
        engine.getAlerts().add(alert2);

        // When
        var iterator = engine.getAlerts().iterator();

        // Then
        assertTrue(iterator.hasNext());
        assertEquals(alert1, iterator.next());
        assertTrue(iterator.hasNext());
        assertEquals(alert2, iterator.next());
        assertFalse(iterator.hasNext());
    }

    @Test
    @DisplayName("Test combined operations - add transactions and alerts")
    void testCombinedOperationsAddTransactionsAndAlerts() {
        // Given
        FraudDetectorEngine engine = new FraudDetectorEngine();
        String userId = "user123";
        TransactionEvent event = TransactionEvent.builder()
                .timestamp(Instant.now())
                .amount(1500.50)
                .userID(userId)
                .serviceID("service456")
                .build();
        Alert alert = Alert.builder()
                .userId(userId)
                .alertName("High Transaction Alert")
                .alertMessage("Transaction amount is 5x above the user's average in the last 24 hours")
                .alertTime("2024-04-23 10:30:45 AM")
                .build();

        // When
        engine.getUserTransactions().put(userId, List.of(event));
        engine.getAlerts().add(alert);

        // Then
        assertEquals(1, engine.getUserTransactions().size());
        assertEquals(1, engine.getAlerts().size());
        assertTrue(engine.getUserTransactions().containsKey(userId));
        assertEquals(alert, engine.getAlerts().get(0));
    }

    @Test
    @DisplayName("Test toString method")
    void testToString() {
        // Given
        FraudDetectorEngine engine = new FraudDetectorEngine();

        // When
        String toString = engine.toString();

        // Then
        assertNotNull(toString);
        assertTrue(toString.contains("FraudDetectorEngine"));
    }

    @Test
    @DisplayName("Test equals method - same object")
    void testEqualsSameObject() {
        // Given
        FraudDetectorEngine engine = new FraudDetectorEngine();

        // When & Then
        assertEquals(engine, engine);
    }

    @Test
    @DisplayName("Test equals method - equal objects")
    void testEqualsEqualObjects() {
        // Given
        FraudDetectorEngine engine1 = new FraudDetectorEngine();
        FraudDetectorEngine engine2 = new FraudDetectorEngine();

        // When & Then
        assertEquals(engine1, engine2);
    }

    @Test
    @DisplayName("Test equals method - different objects")
    void testEqualsDifferentObjects() {
        // Given
        FraudDetectorEngine engine1 = new FraudDetectorEngine();
        FraudDetectorEngine engine2 = new FraudDetectorEngine();
        engine2.getUserTransactions().put("user123", List.of(
            TransactionEvent.builder().timestamp(Instant.now()).amount(1000.0).userID("user123").serviceID("service1").build()
        ));

        // When & Then
        assertNotEquals(engine1, engine2);
    }

    @Test
    @DisplayName("Test equals method - null")
    void testEqualsNull() {
        // Given
        FraudDetectorEngine engine = new FraudDetectorEngine();

        // When & Then
        assertNotEquals(engine, null);
    }

    @Test
    @DisplayName("Test equals method - different class")
    void testEqualsDifferentClass() {
        // Given
        FraudDetectorEngine engine = new FraudDetectorEngine();

        // When & Then
        assertNotEquals(engine, "string");
    }

    @Test
    @DisplayName("Test hashCode method - equal objects have same hash")
    void testHashCodeEqualObjects() {
        // Given
        FraudDetectorEngine engine1 = new FraudDetectorEngine();
        FraudDetectorEngine engine2 = new FraudDetectorEngine();

        // When & Then
        assertEquals(engine1.hashCode(), engine2.hashCode());
    }

    @Test
    @DisplayName("Test canEqual method")
    void testCanEqual() {
        // Given
        FraudDetectorEngine engine1 = new FraudDetectorEngine();
        FraudDetectorEngine engine2 = new FraudDetectorEngine();

        // When & Then
        assertTrue(engine1.canEqual(engine2));
    }

    @Test
    @DisplayName("Test with null values in userTransactions")
    void testWithNullValuesInUserTransactions() {
        // Given
        FraudDetectorEngine engine = new FraudDetectorEngine();

        // When
        engine.getUserTransactions().put("user123", null);

        // Then
        assertEquals(1, engine.getUserTransactions().size());
        assertTrue(engine.getUserTransactions().containsKey("user123"));
        assertNull(engine.getUserTransactions().get("user123"));
    }

    @Test
    @DisplayName("Test with empty list in userTransactions")
    void testWithEmptyListInUserTransactions() {
        // Given
        FraudDetectorEngine engine = new FraudDetectorEngine();

        // When
        engine.getUserTransactions().put("user123", new ArrayList<>());

        // Then
        assertEquals(1, engine.getUserTransactions().size());
        assertTrue(engine.getUserTransactions().containsKey("user123"));
        assertTrue(engine.getUserTransactions().get("user123").isEmpty());
    }

    @Test
    @DisplayName("Test with null alert in alerts list")
    void testWithNullAlertInAlertsList() {
        // Given
        FraudDetectorEngine engine = new FraudDetectorEngine();

        // When
        engine.getAlerts().add(null);

        // Then
        assertEquals(1, engine.getAlerts().size());
        assertNull(engine.getAlerts().get(0));
    }
}