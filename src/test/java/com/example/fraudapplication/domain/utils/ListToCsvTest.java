package com.example.fraudapplication.domain.utils;

import com.example.fraudapplication.domain.model.TransactionEvent;
import jakarta.servlet.http.HttpServletResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.Mock;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.lang.reflect.Field;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@DisplayName("ListToCsv Tests")
class ListToCsvTest {

    @TempDir
    Path tempDir;

    @Mock
    private HttpServletResponse mockResponse;

    private StringWriter stringWriter;

    @BeforeEach
    void setUp() {
        mockResponse = mock(HttpServletResponse.class);
        stringWriter = new StringWriter();
    }

    @AfterEach
    void tearDown() throws IOException {
        // Clean up any created CSV files
        File[] csvFiles = tempDir.toFile().listFiles((dir, name) -> name.endsWith(".csv"));
        if (csvFiles != null) {
            for (File file : csvFiles) {
                Files.deleteIfExists(file.toPath());
            }
        }
    }

    @Test
    @DisplayName("Test exportCSV with list of TransactionEvent objects")
    void testExportCSVWithListOfTransactionEventObjects() throws IOException {
        // Given
        List<TransactionEvent> dataList = new ArrayList<>();
        dataList.add(TransactionEvent.builder()
                .timestamp(Instant.parse("2024-04-23T10:30:45.123Z"))
                .amount(1500.50)
                .userID("user123")
                .serviceID("service456")
                .build());
        dataList.add(TransactionEvent.builder()
                .timestamp(Instant.parse("2024-04-23T11:30:45.123Z"))
                .amount(2500.75)
                .userID("user789")
                .serviceID("service789")
                .build());

        String fileName = tempDir.resolve("test_export").toString();

        // When
        ListToCsv.exportCSV(dataList, fileName);

        // Then
        File csvFile = new File(fileName + ".csv");
        assertTrue(csvFile.exists());
        String content = Files.readString(csvFile.toPath());
        assertNotNull(content);
        assertTrue(content.contains("timestamp,amount,userID,serviceID"));
        assertTrue(content.contains("user123"));
        assertTrue(content.contains("service456"));
        assertTrue(content.contains("user789"));
        assertTrue(content.contains("service789"));
    }

    @Test
    @DisplayName("Test exportCSV with empty list")
    void testExportCSVWithEmptyList() throws IOException {
        // Given
        List<TransactionEvent> dataList = new ArrayList<>();
        String fileName = tempDir.resolve("test_empty").toString();

        // When
        ListToCsv.exportCSV(dataList, fileName);

        // Then
        File csvFile = new File(fileName + ".csv");
        assertFalse(csvFile.exists());
    }

    @Test
    @DisplayName("Test exportCSV with null list")
    void testExportCSVWithNullList() throws IOException {
        // Given
        String fileName = tempDir.resolve("test_null").toString();

        // When
        ListToCsv.exportCSV(null, fileName);

        // Then
        File csvFile = new File(fileName + ".csv");
        assertFalse(csvFile.exists());
    }

    @Test
    @DisplayName("Test exportCSV with single item")
    void testExportCSVWithSingleItem() throws IOException {
        // Given
        List<TransactionEvent> dataList = new ArrayList<>();
        dataList.add(TransactionEvent.builder()
                .timestamp(Instant.parse("2024-04-23T10:30:45.123Z"))
                .amount(1500.50)
                .userID("user123")
                .serviceID("service456")
                .build());

        String fileName = tempDir.resolve("test_single").toString();

        // When
        ListToCsv.exportCSV(dataList, fileName);

        // Then
        File csvFile = new File(fileName + ".csv");
        assertTrue(csvFile.exists());
        String content = Files.readString(csvFile.toPath());
        assertNotNull(content);
        assertTrue(content.contains("timestamp,amount,userID,serviceID"));
        assertTrue(content.contains("user123"));
        assertTrue(content.contains("service456"));
    }

    @Test
    @DisplayName("Test exportCSV with multiple items")
    void testExportCSVWithMultipleItems() throws IOException {
        // Given
        List<TransactionEvent> dataList = new ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            dataList.add(TransactionEvent.builder()
                    .timestamp(Instant.parse("2024-04-23T10:30:45.123Z"))
                    .amount(1000.0 * i)
                    .userID("user" + i)
                    .serviceID("service" + i)
                    .build());
        }

        String fileName = tempDir.resolve("test_multiple").toString();

        // When
        ListToCsv.exportCSV(dataList, fileName);

        // Then
        File csvFile = new File(fileName + ".csv");
        assertTrue(csvFile.exists());
        String content = Files.readString(csvFile.toPath());
        assertNotNull(content);
        assertTrue(content.contains("timestamp,amount,userID,serviceID"));
        for (int i = 1; i <= 5; i++) {
            assertTrue(content.contains("user" + i));
            assertTrue(content.contains("service" + i));
        }
    }

    @Test
    @DisplayName("Test CSV header generation using reflection")
    void testCSVHeaderGenerationUsingReflection() throws IOException {
        // Given
        List<TransactionEvent> dataList = new ArrayList<>();
        dataList.add(TransactionEvent.builder()
                .timestamp(Instant.parse("2024-04-23T10:30:45.123Z"))
                .amount(1500.50)
                .userID("user123")
                .serviceID("service456")
                .build());

        String fileName = tempDir.resolve("test_header").toString();

        // When
        ListToCsv.exportCSV(dataList, fileName);

        // Then
        File csvFile = new File(fileName + ".csv");
        String content = Files.readString(csvFile.toPath());
        String[] lines = content.split("\n");
        assertEquals(2, lines.length);
        String header = lines[0];
        assertEquals("timestamp,amount,userID,serviceID", header);
    }

    @Test
    @DisplayName("Test CSV data generation using reflection")
    void testCSVDataGenerationUsingReflection() throws IOException {
        // Given
        List<TransactionEvent> dataList = new ArrayList<>();
        dataList.add(TransactionEvent.builder()
                .timestamp(Instant.parse("2024-04-23T10:30:45.123Z"))
                .amount(1500.50)
                .userID("user123")
                .serviceID("service456")
                .build());

        String fileName = tempDir.resolve("test_data").toString();

        // When
        ListToCsv.exportCSV(dataList, fileName);

        // Then
        File csvFile = new File(fileName + ".csv");
        String content = Files.readString(csvFile.toPath());
        String[] lines = content.split("\n");
        assertEquals(2, lines.length);
        String dataLine = lines[1];
        assertTrue(dataLine.contains("2024-04-23T10:30:45.123Z"));
        assertTrue(dataLine.contains("1500.5"));
        assertTrue(dataLine.contains("user123"));
        assertTrue(dataLine.contains("service456"));
    }

    @Test
    @DisplayName("Test exportCSVToFile method")
    void testExportCSVToFileMethod() throws IOException {
        // Given
        List<TransactionEvent> dataList = new ArrayList<>();
        dataList.add(TransactionEvent.builder()
                .timestamp(Instant.parse("2024-04-23T10:30:45.123Z"))
                .amount(1500.50)
                .userID("user123")
                .serviceID("service456")
                .build());

        String fileName = tempDir.resolve("test_file").toString();

        // When
        ListToCsv.exportCSV(dataList, fileName);

        // Then
        File csvFile = new File(fileName + ".csv");
        assertTrue(csvFile.exists());
        assertTrue(csvFile.length() > 0);
    }

    @Test
    @DisplayName("Test with objects containing null fields")
    void testWithObjectsContainingNullFields() throws IOException {
        // Given
        List<TransactionEvent> dataList = new ArrayList<>();
        dataList.add(TransactionEvent.builder()
                .timestamp(null)
                .amount(1500.50)
                .userID(null)
                .serviceID("service456")
                .build());

        String fileName = tempDir.resolve("test_null_fields").toString();

        // When
        ListToCsv.exportCSV(dataList, fileName);

        // Then
        File csvFile = new File(fileName + ".csv");
        assertTrue(csvFile.exists());
        String content = Files.readString(csvFile.toPath());
        String[] lines = content.split("\n");
        assertEquals(2, lines.length);
        String dataLine = lines[1];
        // Null fields should be represented as empty strings
        assertTrue(dataLine.contains(",,"));
        assertTrue(dataLine.contains("service456"));
    }

    @Test
    @DisplayName("Test exportCSVToHttpResponse method")
    void testExportCSVToHttpResponse() throws IOException {
        // Given
        List<TransactionEvent> dataList = new ArrayList<>();
        dataList.add(TransactionEvent.builder()
                .timestamp(Instant.parse("2024-04-23T10:30:45.123Z"))
                .amount(1500.50)
                .userID("user123")
                .serviceID("service456")
                .build());

        when(mockResponse.getWriter()).thenReturn(new PrintWriter(stringWriter));

        // When
        ListToCsv.exportCSV(dataList, mockResponse, "test_response");

        // Then
        verify(mockResponse).setContentType("text/csv");
        verify(mockResponse).setHeader("Content-Disposition", "attachment; filename=\"test_response.csv\"");
        String content = stringWriter.toString();
        assertNotNull(content);
        assertTrue(content.contains("timestamp,amount,userID,serviceID"));
        assertTrue(content.contains("user123"));
        assertTrue(content.contains("service456"));
    }

    @Test
    @DisplayName("Test exportCSVToHttpResponse with empty list")
    void testExportCSVToHttpResponseWithEmptyList() throws IOException {
        // Given
        List<TransactionEvent> dataList = new ArrayList<>();

        when(mockResponse.getWriter()).thenReturn(new PrintWriter(stringWriter));

        // When
        ListToCsv.exportCSV(dataList, mockResponse, "test_empty_response");

        // Then
        // Should not set content type or header for empty list
        verify(mockResponse, never()).setContentType(anyString());
        verify(mockResponse, never()).setHeader(anyString(), anyString());
        String content = stringWriter.toString();
        assertTrue(content.isEmpty());
    }

    @Test
    @DisplayName("Test exportCSVToHttpResponse with null list")
    void testExportCSVToHttpResponseWithNullList() throws IOException {
        // Given
        when(mockResponse.getWriter()).thenReturn(new PrintWriter(stringWriter));

        // When
        ListToCsv.exportCSV(null, mockResponse, "test_null_response");

        // Then
        // Should not set content type or header for null list
        verify(mockResponse, never()).setContentType(anyString());
        verify(mockResponse, never()).setHeader(anyString(), anyString());
        String content = stringWriter.toString();
        assertTrue(content.isEmpty());
    }

    @Test
    @DisplayName("Test CSV file is created with correct extension")
    void testCSVFileCreatedWithCorrectExtension() throws IOException {
        // Given
        List<TransactionEvent> dataList = new ArrayList<>();
        dataList.add(TransactionEvent.builder()
                .timestamp(Instant.parse("2024-04-23T10:30:45.123Z"))
                .amount(1500.50)
                .userID("user123")
                .serviceID("service456")
                .build());

        String fileName = tempDir.resolve("test_extension").toString();

        // When
        ListToCsv.exportCSV(dataList, fileName);

        // Then
        File csvFile = new File(fileName + ".csv");
        assertTrue(csvFile.exists());
        assertTrue(csvFile.getName().endsWith(".csv"));
    }

    @Test
    @DisplayName("Test CSV file content format")
    void testCSVFileContentFormat() throws IOException {
        // Given
        List<TransactionEvent> dataList = new ArrayList<>();
        dataList.add(TransactionEvent.builder()
                .timestamp(Instant.parse("2024-04-23T10:30:45.123Z"))
                .amount(1500.50)
                .userID("user123")
                .serviceID("service456")
                .build());

        String fileName = tempDir.resolve("test_format").toString();

        // When
        ListToCsv.exportCSV(dataList, fileName);

        // Then
        File csvFile = new File(fileName + ".csv");
        String content = Files.readString(csvFile.toPath());
        String[] lines = content.split("\n");
        assertEquals(2, lines.length);
        // Each line should have 4 comma-separated values
        assertEquals(4, lines[0].split(",").length);
        assertEquals(4, lines[1].split(",").length);
    }

    @Test
    @DisplayName("Test CSV with large dataset")
    void testCSVWithLargeDataset() throws IOException {
        // Given
        List<TransactionEvent> dataList = new ArrayList<>();
        for (int i = 1; i <= 100; i++) {
            dataList.add(TransactionEvent.builder()
                    .timestamp(Instant.parse("2024-04-23T10:30:45.123Z"))
                    .amount(1000.0 * i)
                    .userID("user" + i)
                    .serviceID("service" + i)
                    .build());
        }

        String fileName = tempDir.resolve("test_large").toString();

        // When
        ListToCsv.exportCSV(dataList, fileName);

        // Then
        File csvFile = new File(fileName + ".csv");
        assertTrue(csvFile.exists());
        String content = Files.readString(csvFile.toPath());
        String[] lines = content.split("\n");
        assertEquals(101, lines.length); // 1 header + 100 data lines
    }

    @Test
    @DisplayName("Test CSV field order matches reflection order")
    void testCSVFieldOrderMatchesReflectionOrder() throws IOException {
        // Given
        List<TransactionEvent> dataList = new ArrayList<>();
        dataList.add(TransactionEvent.builder()
                .timestamp(Instant.parse("2024-04-23T10:30:45.123Z"))
                .amount(1500.50)
                .userID("user123")
                .serviceID("service456")
                .build());

        String fileName = tempDir.resolve("test_order").toString();

        // When
        ListToCsv.exportCSV(dataList, fileName);

        // Then
        File csvFile = new File(fileName + ".csv");
        String content = Files.readString(csvFile.toPath());
        String[] lines = content.split("\n");
        String header = lines[0];
        String[] fields = header.split(",");
        assertEquals("timestamp", fields[0]);
        assertEquals("amount", fields[1]);
        assertEquals("userID", fields[2]);
        assertEquals("serviceID", fields[3]);
    }

    @Test
    @DisplayName("Test CSV with special characters in data")
    void testCSVWithSpecialCharactersInData() throws IOException {
        // Given
        List<TransactionEvent> dataList = new ArrayList<>();
        dataList.add(TransactionEvent.builder()
                .timestamp(Instant.parse("2024-04-23T10:30:45.123Z"))
                .amount(1500.50)
                .userID("user@123#")
                .serviceID("service$%^")
                .build());

        String fileName = tempDir.resolve("test_special").toString();

        // When
        ListToCsv.exportCSV(dataList, fileName);

        // Then
        File csvFile = new File(fileName + ".csv");
        assertTrue(csvFile.exists());
        String content = Files.readString(csvFile.toPath());
        assertTrue(content.contains("user@123#"));
        assertTrue(content.contains("service$%^"));
    }

    @Test
    @DisplayName("Test CSV with numeric zero values")
    void testCSVWithNumericZeroValues() throws IOException {
        // Given
        List<TransactionEvent> dataList = new ArrayList<>();
        dataList.add(TransactionEvent.builder()
                .timestamp(Instant.parse("2024-04-23T10:30:45.123Z"))
                .amount(0.0)
                .userID("user123")
                .serviceID("service456")
                .build());

        String fileName = tempDir.resolve("test_zero").toString();

        // When
        ListToCsv.exportCSV(dataList, fileName);

        // Then
        File csvFile = new File(fileName + ".csv");
        assertTrue(csvFile.exists());
        String content = Files.readString(csvFile.toPath());
        assertTrue(content.contains("0.0"));
    }

    @Test
    @DisplayName("Test CSV with negative values")
    void testCSVWithNegativeValues() throws IOException {
        // Given
        List<TransactionEvent> dataList = new ArrayList<>();
        dataList.add(TransactionEvent.builder()
                .timestamp(Instant.parse("2024-04-23T10:30:45.123Z"))
                .amount(-1500.50)
                .userID("user123")
                .serviceID("service456")
                .build());

        String fileName = tempDir.resolve("test_negative").toString();

        // When
        ListToCsv.exportCSV(dataList, fileName);

        // Then
        File csvFile = new File(fileName + ".csv");
        assertTrue(csvFile.exists());
        String content = Files.readString(csvFile.toPath());
        assertTrue(content.contains("-1500.5"));
    }

    @Test
    @DisplayName("Test CSV with empty string values")
    void testCSVWithEmptyStringValues() throws IOException {
        // Given
        List<TransactionEvent> dataList = new ArrayList<>();
        dataList.add(TransactionEvent.builder()
                .timestamp(Instant.parse("2024-04-23T10:30:45.123Z"))
                .amount(1500.50)
                .userID("")
                .serviceID("")
                .build());

        String fileName = tempDir.resolve("test_empty_strings").toString();

        // When
        ListToCsv.exportCSV(dataList, fileName);

        // Then
        File csvFile = new File(fileName + ".csv");
        assertTrue(csvFile.exists());
        String content = Files.readString(csvFile.toPath());
        String[] lines = content.split("\n");
        String dataLine = lines[1];
        // Empty strings should be represented as empty fields
        assertTrue(dataLine.contains(",,"));
    }

    @Test
    @DisplayName("Test CSV file is readable after creation")
    void testCSVFileIsReadableAfterCreation() throws IOException {
        // Given
        List<TransactionEvent> dataList = new ArrayList<>();
        dataList.add(TransactionEvent.builder()
                .timestamp(Instant.parse("2024-04-23T10:30:45.123Z"))
                .amount(1500.50)
                .userID("user123")
                .serviceID("service456")
                .build());

        String fileName = tempDir.resolve("test_readable").toString();

        // When
        ListToCsv.exportCSV(dataList, fileName);

        // Then
        File csvFile = new File(fileName + ".csv");
        assertTrue(csvFile.canRead());
        String content = Files.readString(csvFile.toPath());
        assertNotNull(content);
        assertFalse(content.isEmpty());
    }

    @Test
    @DisplayName("Test CSV with different object type")
    void testCSVWithDifferentObjectType() throws IOException {
        // Given
        class TestObject {
            private String field1;
            private Integer field2;
            private Boolean field3;

            public TestObject(String field1, Integer field2, Boolean field3) {
                this.field1 = field1;
                this.field2 = field2;
                this.field3 = field3;
            }
        }

        List<TestObject> dataList = new ArrayList<>();
        dataList.add(new TestObject("value1", 123, true));
        dataList.add(new TestObject("value2", 456, false));

        String fileName = tempDir.resolve("test_object").toString();

        // When - using reflection to access private method
        try {
            java.lang.reflect.Method method = ListToCsv.class.getDeclaredMethod("exportCSVToFile", List.class, String.class);
            method.setAccessible(true);
            method.invoke(null, dataList, fileName);
        } catch (Exception e) {
            fail("Failed to invoke exportCSVToFile method: " + e.getMessage());
        }

        // Then
        File csvFile = new File(fileName + ".csv");
        assertTrue(csvFile.exists());
        String content = Files.readString(csvFile.toPath());
        assertTrue(content.contains("field1,field2,field3"));
        assertTrue(content.contains("value1"));
        assertTrue(content.contains("123"));
        assertTrue(content.contains("true"));
    }
}