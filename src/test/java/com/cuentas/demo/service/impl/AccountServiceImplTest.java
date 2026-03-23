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

    @BeforeEach
    void setUp() {
        account = new Account();
        account.setId(UUID.randomUUID().toString());
        account.setAccountNumber("ACC123456");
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
        assertEquals("ACC123456", response.getAccountNumber());
        verify(accountRepository, times(1)).save(any(Account.class));
    }

    @Test
    void getAccountByNumber_Success() {
        when(accountRepository.findByAccountNumber(anyString())).thenReturn(Optional.of(account));

        AccountResponseDTO response = accountService.getAccountByNumber("ACC123456");

        assertNotNull(response);
        assertEquals("ACC123456", response.getAccountNumber());
        verify(accountRepository, times(1)).findByAccountNumber("ACC123456");
    }

    @Test
    void getAccountByNumber_NotFound_ThrowsException() {
        when(accountRepository.findByAccountNumber(anyString())).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> accountService.getAccountByNumber("ACC999999"));
        verify(accountRepository, times(1)).findByAccountNumber("ACC999999");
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
        when(accountRepository.findByAccountNumber(anyString())).thenReturn(Optional.of(account));
        when(accountRepository.save(any(Account.class))).thenReturn(account);

        AccountRequestDTO updateRequest = new AccountRequestDTO("Jane", "Smith", null, "jane@example.com", "0987654321", null);
        AccountResponseDTO response = accountService.updateAccount("ACC123456", updateRequest);

        assertNotNull(response);
        verify(accountRepository, times(1)).findByAccountNumber("ACC123456");
        verify(accountRepository, times(1)).save(any(Account.class));
    }

    @Test
    void changeStatus_Success() {
        when(accountRepository.findByAccountNumber(anyString())).thenReturn(Optional.of(account));
        when(accountRepository.save(any(Account.class))).thenReturn(account);

        AccountResponseDTO response = accountService.changeStatus("ACC123456", AccountStatus.INACTIVE);

        assertNotNull(response);
        verify(accountRepository, times(1)).findByAccountNumber("ACC123456");
        verify(accountRepository, times(1)).save(any(Account.class));
    }

    @Test
    void deleteAccount_Success() {
        when(accountRepository.findByAccountNumber(anyString())).thenReturn(Optional.of(account));
        when(accountRepository.save(any(Account.class))).thenReturn(account);

        accountService.deleteAccount("ACC123456");

        assertEquals(AccountStatus.INACTIVE, account.getStatus());
        verify(accountRepository, times(1)).findByAccountNumber("ACC123456");
        verify(accountRepository, times(1)).save(account);
    }
}
