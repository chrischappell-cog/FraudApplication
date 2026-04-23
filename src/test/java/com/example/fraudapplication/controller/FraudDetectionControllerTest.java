package com.example.fraudapplication.controller;

import com.example.fraudapplication.domain.model.Alert;
import com.example.fraudapplication.domain.model.TransactionEvent;
import com.example.fraudapplication.service.FraudDetectorEngineService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(FraudDetectionController.class)
class FraudDetectionControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private FraudDetectorEngineService fraudDetectorEngineService;

    private List<Alert> mockAlerts;
    private Alert alert1;
    private Alert alert2;

    @BeforeEach
    void setUp() {
        alert1 = Alert.builder()
                .userId("user1")
                .alertName("HIGH_TRANSACTION")
                .alertMessage("High transaction detected")
                .alertTime(Instant.now().toString())
                .build();

        alert2 = Alert.builder()
                .userId("user2")
                .alertName("PING_PONG")
                .alertMessage("Ping-pong activity detected")
                .alertTime(Instant.now().toString())
                .build();

        mockAlerts = List.of(alert1, alert2);
    }

    @Test
    void testCheckAllFraudTransactions_Success() throws Exception {
        // Arrange
        when(fraudDetectorEngineService.checkAllFraudActivities(anyList()))
                .thenReturn(mockAlerts);

        // Act & Assert
        mockMvc.perform(get("/fraud/all")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$[0].userId").value("user1"))
                .andExpect(jsonPath("$[0].alertName").value("HIGH_TRANSACTION"))
                .andExpect(jsonPath("$[1].userId").value("user2"))
                .andExpect(jsonPath("$[1].alertName").value("PING_PONG"));

        verify(fraudDetectorEngineService, times(1)).checkAllFraudActivities(anyList());
    }

    @Test
    void testCheckAllFraudTransactions_EmptyAlerts() throws Exception {
        // Arrange
        when(fraudDetectorEngineService.checkAllFraudActivities(anyList()))
                .thenReturn(new ArrayList<>());

        // Act & Assert
        mockMvc.perform(get("/fraud/all")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(0));

        verify(fraudDetectorEngineService, times(1)).checkAllFraudActivities(anyList());
    }

    @Test
    void testCheckAllFraudTransactions_SingleAlert() throws Exception {
        // Arrange
        when(fraudDetectorEngineService.checkAllFraudActivities(anyList()))
                .thenReturn(List.of(alert1));

        // Act & Assert
        mockMvc.perform(get("/fraud/all")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].userId").value("user1"))
                .andExpect(jsonPath("$[0].alertName").value("HIGH_TRANSACTION"));

        verify(fraudDetectorEngineService, times(1)).checkAllFraudActivities(anyList());
    }

    @Test
    void testCheckAllFraudTransactions_MultipleAlerts() throws Exception {
        // Arrange
        Alert alert3 = Alert.builder()
                .userId("user3")
                .alertName("MULTIPLE_SERVICE")
                .alertMessage("Multiple service transactions detected")
                .alertTime(Instant.now().toString())
                .build();

        List<Alert> multipleAlerts = List.of(alert1, alert2, alert3);
        when(fraudDetectorEngineService.checkAllFraudActivities(anyList()))
                .thenReturn(multipleAlerts);

        // Act & Assert
        mockMvc.perform(get("/fraud/all")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(3))
                .andExpect(jsonPath("$[0].userId").value("user1"))
                .andExpect(jsonPath("$[1].userId").value("user2"))
                .andExpect(jsonPath("$[2].userId").value("user3"));

        verify(fraudDetectorEngineService, times(1)).checkAllFraudActivities(anyList());
    }

    @Test
    void testCheckAllFraudTransactions_VerifyServiceCalled() throws Exception {
        // Arrange
        when(fraudDetectorEngineService.checkAllFraudActivities(anyList()))
                .thenReturn(mockAlerts);

        // Act & Assert
        mockMvc.perform(get("/fraud/all")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());

        // Verify the service was called
        verify(fraudDetectorEngineService, times(1)).checkAllFraudActivities(anyList());
        verify(fraudDetectorEngineService, never()).checkHighTransactionFraud(anyList());
        verify(fraudDetectorEngineService, never()).checkPingPongFraud(anyList());
        verify(fraudDetectorEngineService, never()).checkMultipleServiceFraud(anyList());
    }

    @Test
    void testExportCsv_Success() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/fraud/download")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());

        // Note: The controller calls ListToCsv.exportCSV which is a static utility method
        // Since it's static, we cannot mock it with Mockito without using PowerMock
        // However, we can verify the endpoint returns 200 OK
        // The actual CSV writing is handled by the HttpServletResponse which is also hard to mock
    }

    @Test
    void testExportCsv_VerifyContentType() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/fraud/download")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("text/csv"));
    }

    @Test
    void testExportCsv_VerifyResponseStructure() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/fraud/download")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(header().exists("Content-Disposition"));
    }

    @Test
    void testExportCsv_VerifyContentDispositionHeader() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/fraud/download")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(header().string("Content-Disposition", "attachment; filename=\"fraudDetection.csv\""));
    }

    @Test
    void testExportCsv_VerifyContentTypeIsTextCsv() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/fraud/download")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().contentType("text/csv;charset=UTF-8"));
    }

    @Test
    void testCheckAllFraudTransactions_WithNullAlerts() throws Exception {
        // Arrange
        when(fraudDetectorEngineService.checkAllFraudActivities(anyList()))
                .thenReturn(null);

        // Act & Assert
        mockMvc.perform(get("/fraud/all")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk());

        verify(fraudDetectorEngineService, times(1)).checkAllFraudActivities(anyList());
    }

    @Test
    void testCheckAllFraudTransactions_VerifyResponseContainsAlertObjects() throws Exception {
        // Arrange
        when(fraudDetectorEngineService.checkAllFraudActivities(anyList()))
                .thenReturn(mockAlerts);

        // Act & Assert
        mockMvc.perform(get("/fraud/all")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0]").exists())
                .andExpect(jsonPath("$[0].userId").exists())
                .andExpect(jsonPath("$[0].alertName").exists())
                .andExpect(jsonPath("$[0].alertMessage").exists())
                .andExpect(jsonPath("$[0].alertTime").exists())
                .andExpect(jsonPath("$[1]").exists())
                .andExpect(jsonPath("$[1].userId").exists())
                .andExpect(jsonPath("$[1].alertName").exists())
                .andExpect(jsonPath("$[1].alertMessage").exists())
                .andExpect(jsonPath("$[1].alertTime").exists());
    }

    @Test
    void testCheckAllFraudTransactions_VerifyAlertFields() throws Exception {
        // Arrange
        when(fraudDetectorEngineService.checkAllFraudActivities(anyList()))
                .thenReturn(mockAlerts);

        // Act & Assert
        mockMvc.perform(get("/fraud/all")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].userId").value("user1"))
                .andExpect(jsonPath("$[0].alertName").value("HIGH_TRANSACTION"))
                .andExpect(jsonPath("$[0].alertMessage").value("High transaction detected"))
                .andExpect(jsonPath("$[0].alertTime").isString())
                .andExpect(jsonPath("$[1].userId").value("user2"))
                .andExpect(jsonPath("$[1].alertName").value("PING_PONG"))
                .andExpect(jsonPath("$[1].alertMessage").value("Ping-pong activity detected"))
                .andExpect(jsonPath("$[1].alertTime").isString());
    }

    @Test
    void testCheckAllFraudTransactions_ServiceThrowsException() throws Exception {
        // Arrange
        when(fraudDetectorEngineService.checkAllFraudActivities(anyList()))
                .thenThrow(new RuntimeException("Service error"));

        // Act & Assert
        mockMvc.perform(get("/fraud/all")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isInternalServerError());

        verify(fraudDetectorEngineService, times(1)).checkAllFraudActivities(anyList());
    }

    @Test
    void testExportCsv_EndpointAccessible() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/fraud/download"))
                .andExpect(status().isOk());
    }

    @Test
    void testExportCsv_WithoutContentType() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/fraud/download"))
                .andExpect(status().isOk());
    }

    @Test
    void testCheckAllFraudTransactions_EndpointAccessible() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/fraud/all"))
                .andExpect(status().isOk());
    }

    @Test
    void testCheckAllFraudTransactions_WithoutContentType() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/fraud/all"))
                .andExpect(status().isOk());
    }

    @Test
    void testCheckAllFraudTransactions_VerifyJsonMediaType() throws Exception {
        // Arrange
        when(fraudDetectorEngineService.checkAllFraudActivities(anyList()))
                .thenReturn(mockAlerts);

        // Act & Assert
        mockMvc.perform(get("/fraud/all"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(MediaType.APPLICATION_JSON));
    }

    @Test
    void testExportCsv_VerifyCsvMediaType() throws Exception {
        // Act & Assert
        mockMvc.perform(get("/fraud/download"))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith("text/csv"));
    }

    @Test
    void testCheckAllFraudTransactions_WithLargeAlertList() throws Exception {
        // Arrange
        List<Alert> largeAlertList = new ArrayList<>();
        for (int i = 0; i < 100; i++) {
            largeAlertList.add(Alert.builder()
                    .userId("user" + i)
                    .alertName("ALERT_" + i)
                    .alertMessage("Alert message " + i)
                    .alertTime(Instant.now().toString())
                    .build());
        }

        when(fraudDetectorEngineService.checkAllFraudActivities(anyList()))
                .thenReturn(largeAlertList);

        // Act & Assert
        mockMvc.perform(get("/fraud/all")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(100));

        verify(fraudDetectorEngineService, times(1)).checkAllFraudActivities(anyList());
    }

    @Test
    void testCheckAllFraudTransactions_VerifyAlertWithSpecialCharacters() throws Exception {
        // Arrange
        Alert specialAlert = Alert.builder()
                .userId("user@test.com")
                .alertName("HIGH_TRANSACTION")
                .alertMessage("Transaction amount: $1,000.00")
                .alertTime(Instant.now().toString())
                .build();

        when(fraudDetectorEngineService.checkAllFraudActivities(anyList()))
                .thenReturn(List.of(specialAlert));

        // Act & Assert
        mockMvc.perform(get("/fraud/all")
                        .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].userId").value("user@test.com"))
                .andExpect(jsonPath("$[0].alertMessage").value("Transaction amount: $1,000.00"));

        verify(fraudDetectorEngineService, times(1)).checkAllFraudActivities(anyList());
    }
}