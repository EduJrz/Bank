package com.cuentas.demo.controller;

import com.cuentas.demo.dto.OperationRequestDTO;
import com.cuentas.demo.dto.OperationResponseDTO;
import com.cuentas.demo.entity.enums.OperationStatus;
import com.cuentas.demo.entity.enums.OperationType;
import com.cuentas.demo.service.OperationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Arrays;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class OperationControllerTest {

    private MockMvc mockMvc;

    @Mock
    private OperationService operationService;

    @InjectMocks
    private OperationController operationController;

    private OperationResponseDTO responseDTO;
    private OperationRequestDTO requestDTO;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(operationController).build();
        responseDTO = new OperationResponseDTO(
                "op123",
                OperationType.TRANSFER,
                OperationStatus.APPLIED,
                new BigDecimal("150.00"),
                "ACC1",
                "ACC2",
                null,
                LocalDateTime.now(),
                LocalDateTime.now(),
                new ArrayList<>()
        );

        requestDTO = new OperationRequestDTO(OperationType.TRANSFER, new BigDecimal("150.00"), "ACC1", "ACC2");
    }

    @Test
    void executeOperation_ReturnsCreated() throws Exception {
        Mockito.when(operationService.execute(any(OperationRequestDTO.class))).thenReturn(responseDTO);

        String json = "{\"type\":\"TRANSFER\",\"amount\":150.00,\"fromAccountId\":\"ACC1\",\"toAccountId\":\"ACC2\"}";
        mockMvc.perform(post("/api/operations")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value("op123"))
                .andExpect(jsonPath("$.type").value("TRANSFER"));
    }

    @Test
    void getOperationById_ReturnsOk() throws Exception {
        Mockito.when(operationService.getOperationById("op123")).thenReturn(responseDTO);

        mockMvc.perform(get("/api/operations/op123"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value("op123"));
    }

    @Test
    void getAllOperations_ReturnsOk() throws Exception {
        Mockito.when(operationService.getAllOperations()).thenReturn(Arrays.asList(responseDTO));

        mockMvc.perform(get("/api/operations"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value("op123"));
    }

    @Test
    void getOperationsByAccount_ReturnsOk() throws Exception {
        Mockito.when(operationService.getOperationsByAccountNumber("ACC1")).thenReturn(Arrays.asList(responseDTO));

        mockMvc.perform(get("/api/operations/account/ACC1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$[0].id").value("op123"));
    }

    @Test
    void reverseOperation_ReturnsCreated() throws Exception {
        OperationResponseDTO reversedResponse = new OperationResponseDTO(
                "rev456",
                OperationType.REVERSAL,
                OperationStatus.APPLIED,
                new BigDecimal("150.00"),
                "ACC1",
                "ACC2",
                "op123",
                LocalDateTime.now(),
                LocalDateTime.now(),
                new ArrayList<>()
        );

        Mockito.when(operationService.reverse(anyString())).thenReturn(reversedResponse);

        mockMvc.perform(post("/api/operations/op123/reverse"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.type").value("REVERSAL"))
                .andExpect(jsonPath("$.reversalOperationId").value("op123"));
    }
}
