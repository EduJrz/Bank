package com.cuentas.demo.service.impl;

import com.cuentas.demo.dto.AccountRequestDTO;
import com.cuentas.demo.dto.AccountResponseDTO;
import com.cuentas.demo.entity.Account;
import com.cuentas.demo.entity.enums.AccountStatus;
import com.cuentas.demo.exception.ResourceNotFoundException;
import com.cuentas.demo.repository.AccountRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AccountServiceImplTest {

    @Mock
    private AccountRepository accountRepository;

    @InjectMocks
    private AccountServiceImpl accountService;

    private Account account;
    private AccountRequestDTO requestDTO;
    private String fixedId;

    @BeforeEach
    void setUp() {
        fixedId = UUID.randomUUID().toString();
        account = new Account();
        account.setId(fixedId);
        account.setAccountNumber("ACC0000001234");
        account.setFirstName("John");
        account.setLastName("Doe");
        account.setEmail("john@example.com");
        account.setPhone("1234567890");
        account.setBalance(new BigDecimal("1000.00"));
        account.setStatus(AccountStatus.ACTIVE);
        account.setCreatedAt(LocalDateTime.now());
        account.setUpdatedAt(LocalDateTime.now());

        requestDTO = new AccountRequestDTO("John", "Doe", null, "john@example.com", "1234567890", new BigDecimal("1000.00"));
    }



    @Test
    void createAccount_Success() {
        when(accountRepository.save(any(Account.class))).thenReturn(account);

        AccountResponseDTO response = accountService.createAccount(requestDTO);

        assertNotNull(response);
        assertEquals("John", response.getFirstName());
        assertEquals("ACC0000001234", response.getAccountNumber());
        verify(accountRepository, times(1)).save(any(Account.class));
    }

    @Test
    void getAccountById_Success() {
        when(accountRepository.findById(anyString())).thenReturn(Optional.of(account));

        AccountResponseDTO response = accountService.getAccountById(fixedId);

        assertNotNull(response);
        assertEquals("ACC0000001234", response.getAccountNumber());
        verify(accountRepository, times(1)).findById(fixedId);
    }

    @Test
    void getAccountById_NotFound_ThrowsException() {
        when(accountRepository.findById(anyString())).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> accountService.getAccountById("unknown-id"));
        verify(accountRepository, times(1)).findById("unknown-id");
    }

    @Test
    void getAllAccounts_Success() {
        when(accountRepository.findAll()).thenReturn(Arrays.asList(account));

        List<AccountResponseDTO> responses = accountService.getAllAccounts();

        assertNotNull(responses);
        assertEquals(1, responses.size());
        verify(accountRepository, times(1)).findAll();
    }

    @Test
    void updateAccount_Success() {
        when(accountRepository.findById(anyString())).thenReturn(Optional.of(account));
        when(accountRepository.save(any(Account.class))).thenReturn(account);

        AccountRequestDTO updateRequest = new AccountRequestDTO("Jane", "Smith", null, "jane@example.com", "0987654321", null);
        AccountResponseDTO response = accountService.updateAccount(fixedId, updateRequest);

        assertNotNull(response);
        verify(accountRepository, times(1)).findById(fixedId);
        verify(accountRepository, times(1)).save(any(Account.class));
    }

    @Test
    void changeStatus_Success() {
        when(accountRepository.findById(anyString())).thenReturn(Optional.of(account));
        when(accountRepository.save(any(Account.class))).thenReturn(account);

        AccountResponseDTO response = accountService.changeStatus(fixedId, AccountStatus.INACTIVE);

        assertNotNull(response);
        verify(accountRepository, times(1)).findById(fixedId);
        verify(accountRepository, times(1)).save(any(Account.class));
    }
}
