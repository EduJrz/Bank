package com.cuentas.demo.service.impl;

import com.cuentas.demo.dto.OperationRequestDTO;
import com.cuentas.demo.dto.OperationResponseDTO;
import com.cuentas.demo.entity.Account;
import com.cuentas.demo.entity.Operation;
import com.cuentas.demo.entity.Registry;
import com.cuentas.demo.entity.enums.AccountStatus;
import com.cuentas.demo.entity.enums.DirectionCode;
import com.cuentas.demo.entity.enums.OperationStatus;
import com.cuentas.demo.entity.enums.OperationType;
import com.cuentas.demo.exception.InsufficientFundsException;
import com.cuentas.demo.exception.ResourceNotFoundException;
import com.cuentas.demo.repository.AccountRepository;
import com.cuentas.demo.repository.OperationRepository;
import com.cuentas.demo.repository.RegistryRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OperationServiceImplTest {

    @Mock
    private OperationRepository operationRepository;

    @Mock
    private RegistryRepository registryRepository;

    @Mock
    private AccountRepository accountRepository;

    @InjectMocks
    private OperationServiceImpl operationService;

    private Account fromAccount;
    private Account toAccount;
    private Operation operation;
    private OperationRequestDTO requestDTO;

    @BeforeEach
    void setUp() {
        fromAccount = new Account();
        fromAccount.setId(UUID.randomUUID().toString());
        fromAccount.setAccountNumber("ACC1");
        fromAccount.setBalance(new BigDecimal("1000.00"));
        fromAccount.setStatus(AccountStatus.ACTIVE);

        toAccount = new Account();
        toAccount.setId(UUID.randomUUID().toString());
        toAccount.setAccountNumber("ACC2");
        toAccount.setBalance(new BigDecimal("500.00"));
        toAccount.setStatus(AccountStatus.ACTIVE);

        operation = new Operation();
        operation.setId("op123");
        operation.setType(OperationType.TRANSFER);
        operation.setStatus(OperationStatus.APPLIED);
        operation.setAmount(new BigDecimal("100.00"));
        operation.setFromAccount(fromAccount);
        operation.setToAccount(toAccount);
    }

    @Test
    void execute_Deposit_Success() {
        requestDTO = new OperationRequestDTO(OperationType.DEPOSIT, new BigDecimal("100.00"), null, "ACC2");
        when(accountRepository.findById("ACC2")).thenReturn(Optional.of(toAccount));
        when(operationRepository.save(any(Operation.class))).thenAnswer(i -> i.getArguments()[0]);
        when(registryRepository.saveAll(anyList())).thenReturn(List.of());

        OperationResponseDTO response = operationService.execute(requestDTO);

        assertNotNull(response);
        assertEquals(OperationType.DEPOSIT, response.getType());
        assertEquals(new BigDecimal("600.00"), toAccount.getBalance()); // 500 + 100
        verify(accountRepository, times(1)).save(toAccount);
    }

    @Test
    void execute_Deposit_AccountInactive_ThrowsException() {
        requestDTO = new OperationRequestDTO(OperationType.DEPOSIT, new BigDecimal("100.00"), null, "ACC2");
        toAccount.setStatus(AccountStatus.INACTIVE);
        when(accountRepository.findById("ACC2")).thenReturn(Optional.of(toAccount));

        assertThrows(com.cuentas.demo.exception.AccountInactiveException.class, () -> operationService.execute(requestDTO));
    }

    @Test
    void execute_Withdrawal_Success() {
        requestDTO = new OperationRequestDTO(OperationType.WITHDRAWAL, new BigDecimal("100.00"), "ACC1", null);
        when(accountRepository.findById("ACC1")).thenReturn(Optional.of(fromAccount));
        when(operationRepository.save(any(Operation.class))).thenAnswer(i -> i.getArguments()[0]);
        when(registryRepository.saveAll(anyList())).thenReturn(List.of());

        OperationResponseDTO response = operationService.execute(requestDTO);

        assertNotNull(response);
        assertEquals(OperationType.WITHDRAWAL, response.getType());
        assertEquals(new BigDecimal("900.00"), fromAccount.getBalance()); // 1000 - 100
        verify(accountRepository, times(1)).save(fromAccount);
    }

    @Test
    void execute_Withdrawal_InsufficientFunds() {
        requestDTO = new OperationRequestDTO(OperationType.WITHDRAWAL, new BigDecimal("2000.00"), "ACC1", null);
        when(accountRepository.findById("ACC1")).thenReturn(Optional.of(fromAccount));

        assertThrows(InsufficientFundsException.class, () -> operationService.execute(requestDTO));
    }

    @Test
    void execute_Transfer_Success() {
        requestDTO = new OperationRequestDTO(OperationType.TRANSFER, new BigDecimal("100.00"), "ACC1", "ACC2");
        when(accountRepository.findById("ACC1")).thenReturn(Optional.of(fromAccount));
        when(accountRepository.findById("ACC2")).thenReturn(Optional.of(toAccount));
        when(operationRepository.save(any(Operation.class))).thenAnswer(i -> i.getArguments()[0]);
        when(registryRepository.saveAll(anyList())).thenReturn(List.of());

        OperationResponseDTO response = operationService.execute(requestDTO);

        assertNotNull(response);
        assertEquals(OperationType.TRANSFER, response.getType());
        assertEquals(new BigDecimal("900.00"), fromAccount.getBalance());
        assertEquals(new BigDecimal("600.00"), toAccount.getBalance());
        verify(accountRepository, times(2)).save(any(Account.class));
    }

    @Test
    void execute_Charge_Success() {
        requestDTO = new OperationRequestDTO(OperationType.CHARGE, new BigDecimal("2000.00"), "ACC1", null);
        when(accountRepository.findById("ACC1")).thenReturn(Optional.of(fromAccount));
        when(operationRepository.save(any(Operation.class))).thenAnswer(i -> i.getArguments()[0]);
        when(registryRepository.saveAll(anyList())).thenReturn(List.of());

        OperationResponseDTO response = operationService.execute(requestDTO);

        assertNotNull(response);
        assertEquals(OperationType.CHARGE, response.getType());
        // Negative balance allowed for charges
        assertEquals(new BigDecimal("-1000.00"), fromAccount.getBalance());
        verify(accountRepository, times(1)).save(fromAccount);
    }

    @Test
    void reverse_Success() {
        when(operationRepository.findById("op123")).thenReturn(Optional.of(operation));
        when(operationRepository.save(any(Operation.class))).thenAnswer(i -> i.getArguments()[0]);
        
        Registry reg1 = new Registry(operation, fromAccount, DirectionCode.DEBIT, new BigDecimal("100.00"));
        Registry reg2 = new Registry(operation, toAccount, DirectionCode.CREDIT, new BigDecimal("100.00"));
        when(registryRepository.findByOperationId("op123")).thenReturn(Arrays.asList(reg1, reg2));

        OperationResponseDTO response = operationService.reverse("op123");

        assertNotNull(response);
        assertEquals(OperationType.REVERSAL, response.getType());
        assertEquals(OperationStatus.REVERSED, operation.getStatus());
        assertEquals(new BigDecimal("1100.00"), fromAccount.getBalance()); // 1000 + 100
        assertEquals(new BigDecimal("400.00"), toAccount.getBalance());    // 500 - 100
    }

    @Test
    void reverse_AlreadyReversed_ThrowsException() {
        operation.setStatus(OperationStatus.REVERSED);
        when(operationRepository.findById("op123")).thenReturn(Optional.of(operation));

        assertThrows(IllegalStateException.class, () -> operationService.reverse("op123"));
    }

    @Test
    void getOperationById_NotFound() {
        when(operationRepository.findById("op999")).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> operationService.getOperationById("op999"));
    }

    @Test
    void execute_ReversalReqType_ThrowsException() {
        OperationRequestDTO req = new OperationRequestDTO(OperationType.REVERSAL, BigDecimal.TEN, "ACC1", "ACC2");
        assertThrows(IllegalArgumentException.class, () -> operationService.execute(req));
    }

    @Test
    void execute_MissingAccountId_ThrowsException() {
        OperationRequestDTO req1 = new OperationRequestDTO(OperationType.CHARGE, BigDecimal.TEN, null, null);
        assertThrows(IllegalArgumentException.class, () -> operationService.execute(req1));

        OperationRequestDTO req2 = new OperationRequestDTO(OperationType.DEPOSIT, BigDecimal.TEN, null, null);
        assertThrows(IllegalArgumentException.class, () -> operationService.execute(req2));

        OperationRequestDTO req3 = new OperationRequestDTO(OperationType.WITHDRAWAL, BigDecimal.TEN, null, null);
        assertThrows(IllegalArgumentException.class, () -> operationService.execute(req3));

        OperationRequestDTO req4 = new OperationRequestDTO(OperationType.TRANSFER, BigDecimal.TEN, null, "ACC2");
        assertThrows(IllegalArgumentException.class, () -> operationService.execute(req4));

        OperationRequestDTO req5 = new OperationRequestDTO(OperationType.TRANSFER, BigDecimal.TEN, "ACC1", null);
        assertThrows(IllegalArgumentException.class, () -> operationService.execute(req5));

        OperationRequestDTO req6 = new OperationRequestDTO(OperationType.TRANSFER, BigDecimal.TEN, "ACC1", "ACC1");
        assertThrows(IllegalArgumentException.class, () -> operationService.execute(req6));
    }

    @Test
    void queries_Success() {
        when(operationRepository.findById("op123")).thenReturn(Optional.of(operation));
        when(operationRepository.findAll()).thenReturn(List.of(operation));
        when(accountRepository.findById("ACC1")).thenReturn(Optional.of(fromAccount));
        when(operationRepository.findByFromAccountIdOrToAccountId(fromAccount.getId(), fromAccount.getId())).thenReturn(List.of(operation));

        assertNotNull(operationService.getOperationById("op123"));
        assertEquals(1, operationService.getAllOperations().size());
        assertEquals(1, operationService.getOperationsByAccountNumber("ACC1").size());
    }

    @Test
    void reverse_InvalidState_ThrowsException() {
        operation.setStatus(OperationStatus.REJECTED); // Status != APPLIED
        when(operationRepository.findById("op123")).thenReturn(Optional.of(operation));
        assertThrows(IllegalStateException.class, () -> operationService.reverse("op123"));
        
        operation.setStatus(OperationStatus.APPLIED);
        operation.setType(OperationType.REVERSAL); // Cannot reverse a reversal
        assertThrows(IllegalStateException.class, () -> operationService.reverse("op123"));
    }

    @Test
    void reverse_OtherTypes_Success() {
        when(operationRepository.save(any(Operation.class))).thenAnswer(i -> i.getArguments()[0]);
        when(registryRepository.saveAll(anyList())).thenReturn(List.of());

        // Test reversing a WITHDRAWAL
        operation.setType(OperationType.WITHDRAWAL);
        operation.setToAccount(null);
        when(operationRepository.findById("op123")).thenReturn(Optional.of(operation));
        when(registryRepository.findByOperationId("op123")).thenReturn(List.of(new Registry(operation, fromAccount, DirectionCode.DEBIT, BigDecimal.TEN)));
        
        OperationResponseDTO r1 = operationService.reverse("op123");
        assertEquals(OperationType.REVERSAL, r1.getType());

        // Test reversing a DEPOSIT
        Operation opDeposit = new Operation();
        opDeposit.setId("opDep");
        opDeposit.setType(OperationType.DEPOSIT);
        opDeposit.setStatus(OperationStatus.APPLIED);
        opDeposit.setAmount(new BigDecimal("100"));
        opDeposit.setToAccount(toAccount);
        
        when(operationRepository.findById("opDep")).thenReturn(Optional.of(opDeposit));
        when(registryRepository.findByOperationId("opDep")).thenReturn(List.of(new Registry(opDeposit, toAccount, DirectionCode.CREDIT, BigDecimal.TEN)));
        
        OperationResponseDTO r2 = operationService.reverse("opDep");
        assertEquals(OperationType.REVERSAL, r2.getType());
    }
}
