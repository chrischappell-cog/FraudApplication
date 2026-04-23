package com.example.fraudapplication.domain.utils;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("DateUtils Tests")
class DateUtilsTest {

    @Test
    @DisplayName("Test stringifyDate with standard date and time")
    void testStringifyDateWithStandardDateTime() {
        // Given
        LocalDateTime dateTime = LocalDateTime.of(2024, 4, 23, 10, 30, 45);

        // When
        String result = DateUtils.stringifyDate(dateTime);

        // Then
        assertNotNull(result);
        assertEquals("2024-04-23 10:30:45 AM", result);
    }

    @Test
    @DisplayName("Test stringifyDate with midnight")
    void testStringifyDateWithMidnight() {
        // Given
        LocalDateTime dateTime = LocalDateTime.of(2024, 4, 23, 0, 0, 0);

        // When
        String result = DateUtils.stringifyDate(dateTime);

        // Then
        assertNotNull(result);
        assertEquals("2024-04-23 12:00:00 AM", result);
    }

    @Test
    @DisplayName("Test stringifyDate with noon")
    void testStringifyDateWithNoon() {
        // Given
        LocalDateTime dateTime = LocalDateTime.of(2024, 4, 23, 12, 0, 0);

        // When
        String result = DateUtils.stringifyDate(dateTime);

        // Then
        assertNotNull(result);
        assertEquals("2024-04-23 12:00:00 PM", result);
    }

    @Test
    @DisplayName("Test stringifyDate with different hours - morning")
    void testStringifyDateWithDifferentHoursMorning() {
        // Given
        LocalDateTime dateTime1 = LocalDateTime.of(2024, 4, 23, 1, 15, 30);
        LocalDateTime dateTime2 = LocalDateTime.of(2024, 4, 23, 6, 30, 45);
        LocalDateTime dateTime3 = LocalDateTime.of(2024, 4, 23, 11, 59, 59);

        // When
        String result1 = DateUtils.stringifyDate(dateTime1);
        String result2 = DateUtils.stringifyDate(dateTime2);
        String result3 = DateUtils.stringifyDate(dateTime3);

        // Then
        assertEquals("2024-04-23 1:15:30 AM", result1);
        assertEquals("2024-04-23 6:30:45 AM", result2);
        assertEquals("2024-04-23 11:59:59 AM", result3);
    }

    @Test
    @DisplayName("Test stringifyDate with different hours - afternoon")
    void testStringifyDateWithDifferentHoursAfternoon() {
        // Given
        LocalDateTime dateTime1 = LocalDateTime.of(2024, 4, 23, 13, 15, 30);
        LocalDateTime dateTime2 = LocalDateTime.of(2024, 4, 23, 18, 30, 45);
        LocalDateTime dateTime3 = LocalDateTime.of(2024, 4, 23, 23, 59, 59);

        // When
        String result1 = DateUtils.stringifyDate(dateTime1);
        String result2 = DateUtils.stringifyDate(dateTime2);
        String result3 = DateUtils.stringifyDate(dateTime3);

        // Then
        assertEquals("2024-04-23 1:15:30 PM", result1);
        assertEquals("2024-04-23 6:30:45 PM", result2);
        assertEquals("2024-04-23 11:59:59 PM", result3);
    }

    @Test
    @DisplayName("Test stringifyDate with different dates")
    void testStringifyDateWithDifferentDates() {
        // Given
        LocalDateTime dateTime1 = LocalDateTime.of(2024, 1, 1, 12, 0, 0);
        LocalDateTime dateTime2 = LocalDateTime.of(2024, 6, 15, 12, 0, 0);
        LocalDateTime dateTime3 = LocalDateTime.of(2024, 12, 31, 12, 0, 0);
        LocalDateTime dateTime4 = LocalDateTime.of(2023, 12, 31, 12, 0, 0);
        LocalDateTime dateTime5 = LocalDateTime.of(2025, 1, 1, 12, 0, 0);

        // When
        String result1 = DateUtils.stringifyDate(dateTime1);
        String result2 = DateUtils.stringifyDate(dateTime2);
        String result3 = DateUtils.stringifyDate(dateTime3);
        String result4 = DateUtils.stringifyDate(dateTime4);
        String result5 = DateUtils.stringifyDate(dateTime5);

        // Then
        assertEquals("2024-01-01 12:00:00 PM", result1);
        assertEquals("2024-06-15 12:00:00 PM", result2);
        assertEquals("2024-12-31 12:00:00 PM", result3);
        assertEquals("2023-12-31 12:00:00 PM", result4);
        assertEquals("2025-01-01 12:00:00 PM", result5);
    }

    @Test
    @DisplayName("Test stringifyDate with different months")
    void testStringifyDateWithDifferentMonths() {
        // Given
        LocalDateTime[] dateTimes = {
            LocalDateTime.of(2024, 1, 15, 12, 0, 0),
            LocalDateTime.of(2024, 2, 15, 12, 0, 0),
            LocalDateTime.of(2024, 3, 15, 12, 0, 0),
            LocalDateTime.of(2024, 4, 15, 12, 0, 0),
            LocalDateTime.of(2024, 5, 15, 12, 0, 0),
            LocalDateTime.of(2024, 6, 15, 12, 0, 0),
            LocalDateTime.of(2024, 7, 15, 12, 0, 0),
            LocalDateTime.of(2024, 8, 15, 12, 0, 0),
            LocalDateTime.of(2024, 9, 15, 12, 0, 0),
            LocalDateTime.of(2024, 10, 15, 12, 0, 0),
            LocalDateTime.of(2024, 11, 15, 12, 0, 0),
            LocalDateTime.of(2024, 12, 15, 12, 0, 0)
        };

        // When
        String[] results = new String[dateTimes.length];
        for (int i = 0; i < dateTimes.length; i++) {
            results[i] = DateUtils.stringifyDate(dateTimes[i]);
        }

        // Then
        assertEquals("2024-01-15 12:00:00 PM", results[0]);
        assertEquals("2024-02-15 12:00:00 PM", results[1]);
        assertEquals("2024-03-15 12:00:00 PM", results[2]);
        assertEquals("2024-04-15 12:00:00 PM", results[3]);
        assertEquals("2024-05-15 12:00:00 PM", results[4]);
        assertEquals("2024-06-15 12:00:00 PM", results[5]);
        assertEquals("2024-07-15 12:00:00 PM", results[6]);
        assertEquals("2024-08-15 12:00:00 PM", results[7]);
        assertEquals("2024-09-15 12:00:00 PM", results[8]);
        assertEquals("2024-10-15 12:00:00 PM", results[9]);
        assertEquals("2024-11-15 12:00:00 PM", results[10]);
        assertEquals("2024-12-15 12:00:00 PM", results[11]);
    }

    @Test
    @DisplayName("Test stringifyDate with different days of month")
    void testStringifyDateWithDifferentDaysOfMonth() {
        // Given
        LocalDateTime dateTime1 = LocalDateTime.of(2024, 4, 1, 12, 0, 0);
        LocalDateTime dateTime2 = LocalDateTime.of(2024, 4, 15, 12, 0, 0);
        LocalDateTime dateTime3 = LocalDateTime.of(2024, 4, 30, 12, 0, 0);

        // When
        String result1 = DateUtils.stringifyDate(dateTime1);
        String result2 = DateUtils.stringifyDate(dateTime2);
        String result3 = DateUtils.stringifyDate(dateTime3);

        // Then
        assertEquals("2024-04-01 12:00:00 PM", result1);
        assertEquals("2024-04-15 12:00:00 PM", result2);
        assertEquals("2024-04-30 12:00:00 PM", result3);
    }

    @Test
    @DisplayName("Test stringifyDate with different minutes")
    void testStringifyDateWithDifferentMinutes() {
        // Given
        LocalDateTime dateTime1 = LocalDateTime.of(2024, 4, 23, 10, 0, 0);
        LocalDateTime dateTime2 = LocalDateTime.of(2024, 4, 23, 10, 30, 0);
        LocalDateTime dateTime3 = LocalDateTime.of(2024, 4, 23, 10, 59, 0);

        // When
        String result1 = DateUtils.stringifyDate(dateTime1);
        String result2 = DateUtils.stringifyDate(dateTime2);
        String result3 = DateUtils.stringifyDate(dateTime3);

        // Then
        assertEquals("2024-04-23 10:00:00 AM", result1);
        assertEquals("2024-04-23 10:30:00 AM", result2);
        assertEquals("2024-04-23 10:59:00 AM", result3);
    }

    @Test
    @DisplayName("Test stringifyDate with different seconds")
    void testStringifyDateWithDifferentSeconds() {
        // Given
        LocalDateTime dateTime1 = LocalDateTime.of(2024, 4, 23, 10, 30, 0);
        LocalDateTime dateTime2 = LocalDateTime.of(2024, 4, 23, 10, 30, 30);
        LocalDateTime dateTime3 = LocalDateTime.of(2024, 4, 23, 10, 30, 59);

        // When
        String result1 = DateUtils.stringifyDate(dateTime1);
        String result2 = DateUtils.stringifyDate(dateTime2);
        String result3 = DateUtils.stringifyDate(dateTime3);

        // Then
        assertEquals("2024-04-23 10:30:00 AM", result1);
        assertEquals("2024-04-23 10:30:30 AM", result2);
        assertEquals("2024-04-23 10:30:59 AM", result3);
    }

    @Test
    @DisplayName("Test stringifyDate format string correctness")
    void testStringifyDateFormatStringCorrectness() {
        // Given
        LocalDateTime dateTime = LocalDateTime.of(2024, 4, 23, 14, 30, 45);

        // When
        String result = DateUtils.stringifyDate(dateTime);

        // Then
        assertNotNull(result);
        assertTrue(result.matches("\\d{4}-\\d{2}-\\d{2} \\d{1,2}:\\d{2}:\\d{2} [AP]M"));
        assertTrue(result.startsWith("2024-04-23"));
        assertTrue(result.endsWith("PM"));
    }

    @Test
    @DisplayName("Test stringifyDate with leap year date")
    void testStringifyDateWithLeapYearDate() {
        // Given
        LocalDateTime dateTime = LocalDateTime.of(2024, 2, 29, 12, 0, 0);

        // When
        String result = DateUtils.stringifyDate(dateTime);

        // Then
        assertNotNull(result);
        assertEquals("2024-02-29 12:00:00 PM", result);
    }

    @Test
    @DisplayName("Test stringifyDate with non-leap year date")
    void testStringifyDateWithNonLeapYearDate() {
        // Given
        LocalDateTime dateTime = LocalDateTime.of(2023, 2, 28, 12, 0, 0);

        // When
        String result = DateUtils.stringifyDate(dateTime);

        // Then
        assertNotNull(result);
        assertEquals("2023-02-28 12:00:00 PM", result);
    }

    @Test
    @DisplayName("Test stringifyDate with current time")
    void testStringifyDateWithCurrentTime() {
        // Given
        LocalDateTime now = LocalDateTime.now();

        // When
        String result = DateUtils.stringifyDate(now);

        // Then
        assertNotNull(result);
        assertFalse(result.isEmpty());
        assertTrue(result.matches("\\d{4}-\\d{2}-\\d{2} \\d{1,2}:\\d{2}:\\d{2} [AP]M"));
    }

    @Test
    @DisplayName("Test stringifyDate with single digit hour")
    void testStringifyDateWithSingleDigitHour() {
        // Given
        LocalDateTime dateTime1 = LocalDateTime.of(2024, 4, 23, 1, 0, 0);
        LocalDateTime dateTime2 = LocalDateTime.of(2024, 4, 23, 9, 0, 0);

        // When
        String result1 = DateUtils.stringifyDate(dateTime1);
        String result2 = DateUtils.stringifyDate(dateTime2);

        // Then
        assertEquals("2024-04-23 1:00:00 AM", result1);
        assertEquals("2024-04-23 9:00:00 AM", result2);
    }

    @Test
    @DisplayName("Test stringifyDate with double digit hour")
    void testStringifyDateWithDoubleDigitHour() {
        // Given
        LocalDateTime dateTime1 = LocalDateTime.of(2024, 4, 23, 10, 0, 0);
        LocalDateTime dateTime2 = LocalDateTime.of(2024, 4, 23, 22, 0, 0);

        // When
        String result1 = DateUtils.stringifyDate(dateTime1);
        String result2 = DateUtils.stringifyDate(dateTime2);

        // Then
        assertEquals("2024-04-23 10:00:00 AM", result1);
        assertEquals("2024-04-23 10:00:00 PM", result2);
    }

    @Test
    @DisplayName("Test stringifyDate with single digit minute")
    void testStringifyDateWithSingleDigitMinute() {
        // Given
        LocalDateTime dateTime = LocalDateTime.of(2024, 4, 23, 10, 5, 0);

        // When
        String result = DateUtils.stringifyDate(dateTime);

        // Then
        assertEquals("2024-04-23 10:05:00 AM", result);
    }

    @Test
    @DisplayName("Test stringifyDate with single digit second")
    void testStringifyDateWithSingleDigitSecond() {
        // Given
        LocalDateTime dateTime = LocalDateTime.of(2024, 4, 23, 10, 30, 5);

        // When
        String result = DateUtils.stringifyDate(dateTime);

        // Then
        assertEquals("2024-04-23 10:30:05 AM", result);
    }

    @Test
    @DisplayName("Test stringifyDate returns consistent format for same input")
    void testStringifyDateReturnsConsistentFormatForSameInput() {
        // Given
        LocalDateTime dateTime = LocalDateTime.of(2024, 4, 23, 10, 30, 45);

        // When
        String result1 = DateUtils.stringifyDate(dateTime);
        String result2 = DateUtils.stringifyDate(dateTime);

        // Then
        assertEquals(result1, result2);
    }

    @Test
    @DisplayName("Test stringifyDate with year 2000")
    void testStringifyDateWithYear2000() {
        // Given
        LocalDateTime dateTime = LocalDateTime.of(2000, 1, 1, 0, 0, 0);

        // When
        String result = DateUtils.stringifyDate(dateTime);

        // Then
        assertEquals("2000-01-01 12:00:00 AM", result);
    }

    @Test
    @DisplayName("Test stringifyDate with year 2099")
    void testStringifyDateWithYear2099() {
        // Given
        LocalDateTime dateTime = LocalDateTime.of(2099, 12, 31, 23, 59, 59);

        // When
        String result = DateUtils.stringifyDate(dateTime);

        // Then
        assertEquals("2099-12-31 11:59:59 PM", result);
    }

    @Test
    @DisplayName("Test stringifyDate contains date separator")
    void testStringifyDateContainsDateSeparator() {
        // Given
        LocalDateTime dateTime = LocalDateTime.of(2024, 4, 23, 10, 30, 45);

        // When
        String result = DateUtils.stringifyDate(dateTime);

        // Then
        assertTrue(result.contains("-"));
        assertEquals(2, result.chars().filter(ch -> ch == '-').count());
    }

    @Test
    @DisplayName("Test stringifyDate contains time separator")
    void testStringifyDateContainsTimeSeparator() {
        // Given
        LocalDateTime dateTime = LocalDateTime.of(2024, 4, 23, 10, 30, 45);

        // When
        String result = DateUtils.stringifyDate(dateTime);

        // Then
        assertTrue(result.contains(":"));
        assertEquals(2, result.chars().filter(ch -> ch == ':').count());
    }

    @Test
    @DisplayName("Test stringifyDate contains space between date and time")
    void testStringifyDateContainsSpaceBetweenDateAndTime() {
        // Given
        LocalDateTime dateTime = LocalDateTime.of(2024, 4, 23, 10, 30, 45);

        // When
        String result = DateUtils.stringifyDate(dateTime);

        // Then
        assertTrue(result.contains(" "));
        assertEquals(1, result.chars().filter(ch -> ch == ' ').count());
    }

    @Test
    @DisplayName("Test stringifyDate with various boundary times")
    void testStringifyDateWithVariousBoundaryTimes() {
        // Given
        LocalDateTime[] boundaryTimes = {
            LocalDateTime.of(2024, 4, 23, 0, 0, 1),  // Just after midnight
            LocalDateTime.of(2024, 4, 23, 11, 59, 59), // Just before noon
            LocalDateTime.of(2024, 4, 23, 12, 0, 1),  // Just after noon
            LocalDateTime.of(2024, 4, 23, 23, 59, 59)  // Just before midnight
        };

        // When
        String[] results = new String[boundaryTimes.length];
        for (int i = 0; i < boundaryTimes.length; i++) {
            results[i] = DateUtils.stringifyDate(boundaryTimes[i]);
        }

        // Then
        assertEquals("2024-04-23 12:00:01 AM", results[0]);
        assertEquals("2024-04-23 11:59:59 AM", results[1]);
        assertEquals("2024-04-23 12:00:01 PM", results[2]);
        assertEquals("2024-04-23 11:59:59 PM", results[3]);
    }
}