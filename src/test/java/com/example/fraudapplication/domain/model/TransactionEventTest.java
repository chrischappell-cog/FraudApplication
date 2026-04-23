package com.example.fraudapplication.domain.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("TransactionEvent Model Tests")
class TransactionEventTest {

    @Test
    @DisplayName("Test builder pattern with all fields")
    void testBuilderPatternWithAllFields() {
        // Given
        Instant timestamp = Instant.parse("2024-04-23T10:30:45.123Z");
        double amount = 1500.50;
        String userID = "user123";
        String serviceID = "service456";

        // When
        TransactionEvent event = TransactionEvent.builder()
                .timestamp(timestamp)
                .amount(amount)
                .userID(userID)
                .serviceID(serviceID)
                .build();

        // Then
        assertNotNull(event);
        assertEquals(timestamp, event.getTimestamp());
        assertEquals(amount, event.getAmount());
        assertEquals(userID, event.getUserID());
        assertEquals(serviceID, event.getServiceID());
    }

    @Test
    @DisplayName("Test builder pattern with partial fields")
    void testBuilderPatternWithPartialFields() {
        // When
        TransactionEvent event = TransactionEvent.builder()
                .userID("user789")
                .serviceID("service101")
                .build();

        // Then
        assertNotNull(event);
        assertNull(event.getTimestamp());
        assertEquals(0.0, event.getAmount());
        assertEquals("user789", event.getUserID());
        assertEquals("service101", event.getServiceID());
    }

    @Test
    @DisplayName("Test no-args constructor")
    void testNoArgsConstructor() {
        // When
        TransactionEvent event = new TransactionEvent();

        // Then
        assertNotNull(event);
        assertNull(event.getTimestamp());
        assertEquals(0.0, event.getAmount());
        assertNull(event.getUserID());
        assertNull(event.getServiceID());
    }

    @Test
    @DisplayName("Test all-args constructor")
    void testAllArgsConstructor() {
        // Given
        Instant timestamp = Instant.parse("2024-04-23T14:15:30.456Z");
        double amount = 2500.75;
        String userID = "user999";
        String serviceID = "service888";

        // When
        TransactionEvent event = new TransactionEvent(timestamp, amount, userID, serviceID);

        // Then
        assertNotNull(event);
        assertEquals(timestamp, event.getTimestamp());
        assertEquals(amount, event.getAmount());
        assertEquals(userID, event.getUserID());
        assertEquals(serviceID, event.getServiceID());
    }

    @Test
    @DisplayName("Test setters")
    void testSetters() {
        // Given
        TransactionEvent event = new TransactionEvent();

        // When
        Instant timestamp = Instant.parse("2024-04-23T11:59:59.999Z");
        event.setTimestamp(timestamp);
        event.setAmount(3500.25);
        event.setUserID("user555");
        event.setServiceID("service666");

        // Then
        assertEquals(timestamp, event.getTimestamp());
        assertEquals(3500.25, event.getAmount());
        assertEquals("user555", event.getUserID());
        assertEquals("service666", event.getServiceID());
    }

    @Test
    @DisplayName("Test getters")
    void testGetters() {
        // Given
        Instant timestamp = Instant.parse("2024-04-23T12:00:00.000Z");
        TransactionEvent event = TransactionEvent.builder()
                .timestamp(timestamp)
                .amount(5000.00)
                .userID("user111")
                .serviceID("service222")
                .build();

        // When & Then
        assertEquals(timestamp, event.getTimestamp());
        assertEquals(5000.00, event.getAmount());
        assertEquals("user111", event.getUserID());
        assertEquals("service222", event.getServiceID());
    }

    @Test
    @DisplayName("Test with various Instant timestamps")
    void testWithVariousInstantTimestamps() {
        // Given
        Instant timestamp1 = Instant.parse("2024-01-01T00:00:00.000Z");
        Instant timestamp2 = Instant.parse("2024-06-15T12:30:45.678Z");
        Instant timestamp3 = Instant.parse("2024-12-31T23:59:59.999Z");
        Instant timestamp4 = Instant.now();

        // When
        TransactionEvent event1 = TransactionEvent.builder().timestamp(timestamp1).build();
        TransactionEvent event2 = TransactionEvent.builder().timestamp(timestamp2).build();
        TransactionEvent event3 = TransactionEvent.builder().timestamp(timestamp3).build();
        TransactionEvent event4 = TransactionEvent.builder().timestamp(timestamp4).build();

        // Then
        assertEquals(timestamp1, event1.getTimestamp());
        assertEquals(timestamp2, event2.getTimestamp());
        assertEquals(timestamp3, event3.getTimestamp());
        assertEquals(timestamp4, event4.getTimestamp());
    }

    @Test
    @DisplayName("Test with positive amounts")
    void testWithPositiveAmounts() {
        // Given
        double[] amounts = {0.01, 1.0, 100.50, 1000.0, 10000.99, 999999.99};

        // When & Then
        for (double amount : amounts) {
            TransactionEvent event = TransactionEvent.builder().amount(amount).build();
            assertEquals(amount, event.getAmount());
            assertTrue(event.getAmount() > 0);
        }
    }

    @Test
    @DisplayName("Test with zero amount")
    void testWithZeroAmount() {
        // When
        TransactionEvent event = TransactionEvent.builder().amount(0.0).build();

        // Then
        assertEquals(0.0, event.getAmount());
    }

    @Test
    @DisplayName("Test with negative amounts")
    void testWithNegativeAmounts() {
        // Given
        double[] amounts = {-0.01, -1.0, -100.50, -1000.0, -10000.99};

        // When & Then
        for (double amount : amounts) {
            TransactionEvent event = TransactionEvent.builder().amount(amount).build();
            assertEquals(amount, event.getAmount());
            assertTrue(event.getAmount() < 0);
        }
    }

    @Test
    @DisplayName("Test with various userID values")
    void testWithVariousUserIDValues() {
        // Given
        String[] userIDs = {
            "user1",
            "user_123",
            "user-456",
            "User789",
            "USER999",
            "123456",
            "user@company.com",
            ""
        };

        // When & Then
        for (String userID : userIDs) {
            TransactionEvent event = TransactionEvent.builder().userID(userID).build();
            assertEquals(userID, event.getUserID());
        }
    }

    @Test
    @DisplayName("Test with various serviceID values")
    void testWithVariousServiceIDValues() {
        // Given
        String[] serviceIDs = {
            "service1",
            "service_abc",
            "service-xyz",
            "Service123",
            "SERVICE456",
            "789012",
            "service@provider.com",
            ""
        };

        // When & Then
        for (String serviceID : serviceIDs) {
            TransactionEvent event = TransactionEvent.builder().serviceID(serviceID).build();
            assertEquals(serviceID, event.getServiceID());
        }
    }

    @Test
    @DisplayName("Test with null values")
    void testWithNullValues() {
        // When
        TransactionEvent event = TransactionEvent.builder()
                .timestamp(null)
                .userID(null)
                .serviceID(null)
                .build();

        // Then
        assertNotNull(event);
        assertNull(event.getTimestamp());
        assertEquals(0.0, event.getAmount());
        assertNull(event.getUserID());
        assertNull(event.getServiceID());
    }

    @Test
    @DisplayName("Test with empty string values")
    void testWithEmptyStringValues() {
        // When
        TransactionEvent event = TransactionEvent.builder()
                .userID("")
                .serviceID("")
                .build();

        // Then
        assertNotNull(event);
        assertEquals("", event.getUserID());
        assertEquals("", event.getServiceID());
    }

    @Test
    @DisplayName("Test with very large amount")
    void testWithVeryLargeAmount() {
        // Given
        double largeAmount = Double.MAX_VALUE;

        // When
        TransactionEvent event = TransactionEvent.builder().amount(largeAmount).build();

        // Then
        assertEquals(largeAmount, event.getAmount());
    }

    @Test
    @DisplayName("Test with very small amount")
    void testWithVerySmallAmount() {
        // Given
        double smallAmount = Double.MIN_VALUE;

        // When
        TransactionEvent event = TransactionEvent.builder().amount(smallAmount).build();

        // Then
        assertEquals(smallAmount, event.getAmount());
    }

    @Test
    @DisplayName("Test toString method")
    void testToString() {
        // Given
        Instant timestamp = Instant.parse("2024-04-23T10:30:45.123Z");
        TransactionEvent event = TransactionEvent.builder()
                .timestamp(timestamp)
                .amount(1500.50)
                .userID("user123")
                .serviceID("service456")
                .build();

        // When
        String toString = event.toString();

        // Then
        assertNotNull(toString);
        assertTrue(toString.contains("TransactionEvent"));
        assertTrue(toString.contains("1500.5"));
        assertTrue(toString.contains("user123"));
        assertTrue(toString.contains("service456"));
    }

    @Test
    @DisplayName("Test equals method - same object")
    void testEqualsSameObject() {
        // Given
        Instant timestamp = Instant.parse("2024-04-23T10:30:45.123Z");
        TransactionEvent event = TransactionEvent.builder()
                .timestamp(timestamp)
                .amount(1500.50)
                .userID("user123")
                .serviceID("service456")
                .build();

        // When & Then
        assertEquals(event, event);
    }

    @Test
    @DisplayName("Test equals method - equal objects")
    void testEqualsEqualObjects() {
        // Given
        Instant timestamp = Instant.parse("2024-04-23T10:30:45.123Z");
        TransactionEvent event1 = TransactionEvent.builder()
                .timestamp(timestamp)
                .amount(1500.50)
                .userID("user123")
                .serviceID("service456")
                .build();

        TransactionEvent event2 = TransactionEvent.builder()
                .timestamp(timestamp)
                .amount(1500.50)
                .userID("user123")
                .serviceID("service456")
                .build();

        // When & Then
        assertEquals(event1, event2);
        assertEquals(event2, event1);
    }

    @Test
    @DisplayName("Test equals method - different objects")
    void testEqualsDifferentObjects() {
        // Given
        Instant timestamp1 = Instant.parse("2024-04-23T10:30:45.123Z");
        Instant timestamp2 = Instant.parse("2024-04-23T11:30:45.123Z");
        TransactionEvent event1 = TransactionEvent.builder()
                .timestamp(timestamp1)
                .amount(1500.50)
                .userID("user123")
                .serviceID("service456")
                .build();

        TransactionEvent event2 = TransactionEvent.builder()
                .timestamp(timestamp2)
                .amount(2500.50)
                .userID("user456")
                .serviceID("service789")
                .build();

        // When & Then
        assertNotEquals(event1, event2);
    }

    @Test
    @DisplayName("Test equals method - null")
    void testEqualsNull() {
        // Given
        Instant timestamp = Instant.parse("2024-04-23T10:30:45.123Z");
        TransactionEvent event = TransactionEvent.builder()
                .timestamp(timestamp)
                .amount(1500.50)
                .userID("user123")
                .serviceID("service456")
                .build();

        // When & Then
        assertNotEquals(event, null);
    }

    @Test
    @DisplayName("Test equals method - different class")
    void testEqualsDifferentClass() {
        // Given
        Instant timestamp = Instant.parse("2024-04-23T10:30:45.123Z");
        TransactionEvent event = TransactionEvent.builder()
                .timestamp(timestamp)
                .amount(1500.50)
                .userID("user123")
                .serviceID("service456")
                .build();

        // When & Then
        assertNotEquals(event, "string");
    }

    @Test
    @DisplayName("Test hashCode method - equal objects have same hash")
    void testHashCodeEqualObjects() {
        // Given
        Instant timestamp = Instant.parse("2024-04-23T10:30:45.123Z");
        TransactionEvent event1 = TransactionEvent.builder()
                .timestamp(timestamp)
                .amount(1500.50)
                .userID("user123")
                .serviceID("service456")
                .build();

        TransactionEvent event2 = TransactionEvent.builder()
                .timestamp(timestamp)
                .amount(1500.50)
                .userID("user123")
                .serviceID("service456")
                .build();

        // When & Then
        assertEquals(event1.hashCode(), event2.hashCode());
    }

    @Test
    @DisplayName("Test hashCode method - different objects may have different hash")
    void testHashCodeDifferentObjects() {
        // Given
        Instant timestamp1 = Instant.parse("2024-04-23T10:30:45.123Z");
        Instant timestamp2 = Instant.parse("2024-04-23T11:30:45.123Z");
        TransactionEvent event1 = TransactionEvent.builder()
                .timestamp(timestamp1)
                .amount(1500.50)
                .userID("user123")
                .serviceID("service456")
                .build();

        TransactionEvent event2 = TransactionEvent.builder()
                .timestamp(timestamp2)
                .amount(2500.50)
                .userID("user456")
                .serviceID("service789")
                .build();

        // When & Then
        assertNotEquals(event1.hashCode(), event2.hashCode());
    }

    @Test
    @DisplayName("Test canEqual method")
    void testCanEqual() {
        // Given
        Instant timestamp = Instant.parse("2024-04-23T10:30:45.123Z");
        TransactionEvent event1 = TransactionEvent.builder()
                .timestamp(timestamp)
                .amount(1500.50)
                .userID("user123")
                .serviceID("service456")
                .build();

        TransactionEvent event2 = TransactionEvent.builder()
                .timestamp(timestamp)
                .amount(1500.50)
                .userID("user123")
                .serviceID("service456")
                .build();

        // When & Then
        assertTrue(event1.canEqual(event2));
    }

    @Test
    @DisplayName("Test with special characters in userID and serviceID")
    void testWithSpecialCharacters() {
        // When
        TransactionEvent event = TransactionEvent.builder()
                .userID("user@123#")
                .serviceID("service$%^")
                .build();

        // Then
        assertNotNull(event);
        assertEquals("user@123#", event.getUserID());
        assertEquals("service$%^", event.getServiceID());
    }

    @Test
    @DisplayName("Test with unicode characters in userID and serviceID")
    void testWithUnicodeCharacters() {
        // When
        TransactionEvent event = TransactionEvent.builder()
                .userID("用户123")
                .serviceID("服务456")
                .build();

        // Then
        assertNotNull(event);
        assertEquals("用户123", event.getUserID());
        assertEquals("服务456", event.getServiceID());
    }

    @Test
    @DisplayName("Test setter then getter chain")
    void testSetterThenGetterChain() {
        // Given
        TransactionEvent event = new TransactionEvent();

        // When
        Instant timestamp = Instant.parse("2024-04-23T10:30:45.123Z");
        event.setTimestamp(timestamp);
        assertEquals(timestamp, event.getTimestamp());

        event.setAmount(1000.0);
        assertEquals(1000.0, event.getAmount());

        event.setUserID("chain1");
        assertEquals("chain1", event.getUserID());

        event.setServiceID("chain2");
        assertEquals("chain2", event.getServiceID());
    }

    @Test
    @DisplayName("Test with decimal amounts")
    void testWithDecimalAmounts() {
        // Given
        double[] decimalAmounts = {0.1, 0.01, 0.001, 1.5, 10.25, 100.125, 1000.875};

        // When & Then
        for (double amount : decimalAmounts) {
            TransactionEvent event = TransactionEvent.builder().amount(amount).build();
            assertEquals(amount, event.getAmount(), 0.0001);
        }
    }

    @Test
    @DisplayName("Test with epoch timestamps")
    void testWithEpochTimestamps() {
        // Given
        Instant epoch = Instant.EPOCH;
        Instant now = Instant.now();
        Instant future = Instant.now().plusSeconds(3600);

        // When
        TransactionEvent event1 = TransactionEvent.builder().timestamp(epoch).build();
        TransactionEvent event2 = TransactionEvent.builder().timestamp(now).build();
        TransactionEvent event3 = TransactionEvent.builder().timestamp(future).build();

        // Then
        assertEquals(epoch, event1.getTimestamp());
        assertEquals(now, event2.getTimestamp());
        assertEquals(future, event3.getTimestamp());
    }
}