package com.cuentas.demo.controller;

import com.cuentas.demo.dto.AccountRequestDTO;
import com.cuentas.demo.dto.AccountResponseDTO;
import com.cuentas.demo.entity.enums.AccountStatus;
import com.cuentas.demo.service.AccountService;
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
import java.util.Arrays;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@ExtendWith(MockitoExtension.class)
class AccountControllerTest {

    private MockMvc mockMvc;

    @Mock
    private AccountService accountService;

    @InjectMocks
    private AccountController accountController;

    private AccountResponseDTO responseDTO;
    private AccountRequestDTO requestDTO;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(accountController).build();
        responseDTO = new AccountResponseDTO(
                UUID.randomUUID().toString(),
                "ACC123456",
                "John",
                "Doe",
                null,
                "john@example.com",
                "1234567890",
                new BigDecimal("1000.00"),
                AccountStatus.ACTIVE,
                LocalDateTime.now(),
                LocalDateTime.now()
        );

        requestDTO = new AccountRequestDTO("John", "Doe", null, "john@example.com", "1234567890", new BigDecimal("1000.00"));
    }

    @Test
    void createAccount_ReturnsCreated() throws Exception {
        Mockito.when(accountService.createAccount(any(AccountRequestDTO.class))).thenReturn(responseDTO);

        String json = "{\"firstName\":\"John\",\"lastName\":\"Doe\",\"email\":\"john@example.com\",\"phone\":\"1234567890\",\"balance\":1000.00}";
        mockMvc.perform(post("/api/accounts")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.accountNumber").value("ACC123456"))
                .andExpect(jsonPath("$.firstName").value("John"));
    }

    @Test
    void getAllAccounts_ReturnsOk() throws Exception {
        Mockito.when(accountService.getAllAccounts()).thenReturn(Arrays.asList(responseDTO));

        mockMvc.perform(get("/api/accounts"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].accountNumber").value("ACC123456"));
    }

    @Test
    void getAccount_ReturnsOk() throws Exception {
        Mockito.when(accountService.getAccountByNumber("ACC123456")).thenReturn(responseDTO);

        mockMvc.perform(get("/api/accounts/ACC123456"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accountNumber").value("ACC123456"));
    }

    @Test
    void updateAccount_ReturnsOk() throws Exception {
        Mockito.when(accountService.updateAccount(eq("ACC123456"), any(AccountRequestDTO.class))).thenReturn(responseDTO);

        String json = "{\"firstName\":\"John\",\"lastName\":\"Doe\",\"email\":\"john@example.com\",\"phone\":\"1234567890\",\"balance\":1000.00}";
        mockMvc.perform(put("/api/accounts/ACC123456")
                .contentType(MediaType.APPLICATION_JSON)
                .content(json))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.accountNumber").value("ACC123456"));
    }

    @Test
    void changeStatus_ReturnsOk() throws Exception {
        Mockito.when(accountService.changeStatus("ACC123456", AccountStatus.INACTIVE)).thenReturn(responseDTO);

        mockMvc.perform(patch("/api/accounts/ACC123456/status")
                .param("status", "INACTIVE"))
                .andExpect(status().isOk());
    }

    @Test
    void deleteAccount_ReturnsNoContent() throws Exception {
        Mockito.doNothing().when(accountService).deleteAccount("ACC123456");

        mockMvc.perform(delete("/api/accounts/ACC123456"))
                .andExpect(status().isNoContent());
    }
}
