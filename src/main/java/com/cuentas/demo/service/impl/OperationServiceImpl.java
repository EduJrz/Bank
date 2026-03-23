package com.cuentas.demo.service.impl;

import com.cuentas.demo.dto.OperationRequestDTO;
import com.cuentas.demo.dto.OperationResponseDTO;
import com.cuentas.demo.dto.RegistryResponseDTO;
import com.cuentas.demo.entity.Account;
import com.cuentas.demo.entity.Operation;
import com.cuentas.demo.entity.Registry;
import com.cuentas.demo.entity.enums.AccountStatus;
import com.cuentas.demo.entity.enums.DirectionCode;
import com.cuentas.demo.entity.enums.OperationStatus;
import com.cuentas.demo.entity.enums.OperationType;
import com.cuentas.demo.exception.AccountInactiveException;
import com.cuentas.demo.exception.InsufficientFundsException;
import com.cuentas.demo.exception.ResourceNotFoundException;
import com.cuentas.demo.repository.AccountRepository;
import com.cuentas.demo.repository.OperationRepository;
import com.cuentas.demo.repository.RegistryRepository;
import com.cuentas.demo.service.OperationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class OperationServiceImpl implements OperationService {

    private final OperationRepository operationRepository;
    private final RegistryRepository registryRepository;
    private final AccountRepository accountRepository;

    public OperationServiceImpl(OperationRepository operationRepository,
                                RegistryRepository registryRepository,
                                AccountRepository accountRepository) {
        this.operationRepository = operationRepository;
        this.registryRepository = registryRepository;
        this.accountRepository = accountRepository;
    }

    // ── Main Entry Point ──────────────────────────────────────────────────────

    @Override
    @Transactional
    public OperationResponseDTO execute(OperationRequestDTO request) {
        return switch (request.getType()) {
            case DEPOSIT    -> executeDeposit(request);
            case WITHDRAWAL -> executeWithdrawal(request);
            case TRANSFER   -> executeTransfer(request);
            case CHARGE     -> executeCharge(request);
            case REVERSAL   -> throw new IllegalArgumentException("Use the specialized endpoint to reverse an operation.");
        };
    }

    // ── Queries ───────────────────────────────────────────────────────────────

    @Override
    @Transactional(readOnly = true)
    public OperationResponseDTO getOperationById(String id) {
        Operation op = operationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Operation", id));
        return toResponseDTO(op);
    }

    @Override
    @Transactional(readOnly = true)
    public List<OperationResponseDTO> getAllOperations() {
        return operationRepository.findAll()
                .stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional(readOnly = true)
    public List<OperationResponseDTO> getOperationsByAccountNumber(String accountNumber) {
        Account account = findAccountByNumberOrThrow(accountNumber);
        return operationRepository
                .findByFromAccountIdOrToAccountId(account.getId(), account.getId())
                .stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }

    // ── Domain Logic ──────────────────────────────────────────────────────────

    /**
     * CHARGE: bank-initiated debit on fromAccount (fee, commission, etc.)
     * - No sufficient-funds check — the bank can always apply charges.
     * - Generates one Registry entry: DEBIT for fromAccount.
     */
    private OperationResponseDTO executeCharge(OperationRequestDTO request) {
        if (request.getFromAccountId() == null || request.getFromAccountId().isBlank()) {
            throw new IllegalArgumentException("CHARGE requires a fromAccountId (account number).");
        }

        Account fromAccount = findActiveAccountByNumber(request.getFromAccountId());
        fromAccount.setBalance(fromAccount.getBalance().subtract(request.getAmount()));
        accountRepository.save(fromAccount);

        Operation savedOp = operationRepository.save(
                buildOperation(OperationType.CHARGE, request.getAmount(), fromAccount, null));

        List<Registry> entries = List.of(
                buildRegistry(savedOp, fromAccount, DirectionCode.DEBIT, request.getAmount()));
        registryRepository.saveAll(entries);

        return toResponseDTO(savedOp, entries);
    }

    private OperationResponseDTO executeDeposit(OperationRequestDTO request) {
        if (request.getToAccountId() == null || request.getToAccountId().isBlank()) {
            throw new IllegalArgumentException("DEPOSIT requires a toAccountId (account number).");
        }

        Account toAccount = findActiveAccountByNumber(request.getToAccountId());
        toAccount.setBalance(toAccount.getBalance().add(request.getAmount()));
        accountRepository.save(toAccount);

        Operation savedOp = operationRepository.save(buildOperation(request.getType(), request.getAmount(), null, toAccount));

        List<Registry> entries = List.of(buildRegistry(savedOp, toAccount, DirectionCode.CREDIT, request.getAmount()));
        registryRepository.saveAll(entries);

        return toResponseDTO(savedOp, entries);
    }

    private OperationResponseDTO executeWithdrawal(OperationRequestDTO request) {
        if (request.getFromAccountId() == null || request.getFromAccountId().isBlank()) {
            throw new IllegalArgumentException("WITHDRAWAL requires a fromAccountId (account number).");
        }

        Account fromAccount = findActiveAccountByNumber(request.getFromAccountId());

        if (request.getAmount().compareTo(fromAccount.getBalance()) > 0) {
            throw new InsufficientFundsException(request.getAmount(), fromAccount.getBalance());
        }

        fromAccount.setBalance(fromAccount.getBalance().subtract(request.getAmount()));
        accountRepository.save(fromAccount);

        Operation savedOp = operationRepository.save(buildOperation(request.getType(), request.getAmount(), fromAccount, null));

        List<Registry> entries = List.of(buildRegistry(savedOp, fromAccount, DirectionCode.DEBIT, request.getAmount()));
        registryRepository.saveAll(entries);

        return toResponseDTO(savedOp, entries);
    }

    private OperationResponseDTO executeTransfer(OperationRequestDTO request) {
        if (request.getFromAccountId() == null || request.getFromAccountId().isBlank()) {
            throw new IllegalArgumentException("TRANSFER requires a fromAccountId (account number).");
        }
        if (request.getToAccountId() == null || request.getToAccountId().isBlank()) {
            throw new IllegalArgumentException("TRANSFER requires a toAccountId (account number).");
        }
        if (request.getFromAccountId().equals(request.getToAccountId())) {
            throw new IllegalArgumentException("fromAccountId and toAccountId must be different.");
        }

        Account fromAccount = findActiveAccountByNumber(request.getFromAccountId());
        Account toAccount   = findActiveAccountByNumber(request.getToAccountId());

        if (request.getAmount().compareTo(fromAccount.getBalance()) > 0) {
            throw new InsufficientFundsException(request.getAmount(), fromAccount.getBalance());
        }

        fromAccount.setBalance(fromAccount.getBalance().subtract(request.getAmount()));
        toAccount.setBalance(toAccount.getBalance().add(request.getAmount()));
        accountRepository.save(fromAccount);
        accountRepository.save(toAccount);

        Operation savedOp = operationRepository.save(buildOperation(request.getType(), request.getAmount(), fromAccount, toAccount));

        List<Registry> entries = new ArrayList<>();
        entries.add(buildRegistry(savedOp, fromAccount, DirectionCode.DEBIT,  request.getAmount()));
        entries.add(buildRegistry(savedOp, toAccount,   DirectionCode.CREDIT, request.getAmount()));
        registryRepository.saveAll(entries);

        return toResponseDTO(savedOp, entries);
    }

    @Override
    @Transactional
    public OperationResponseDTO reverse(String operationId) {
        Operation originalOp = operationRepository.findById(operationId)
                .orElseThrow(() -> new ResourceNotFoundException("Operation", operationId));

        if (originalOp.getStatus() == OperationStatus.REVERSED) {
            throw new IllegalStateException("Operation has already been reversed: " + operationId);
        }
        if (originalOp.getStatus() != OperationStatus.APPLIED) {
            throw new IllegalStateException("Only APPLIED operations can be reversed. Current status: " + originalOp.getStatus());
        }
        if (originalOp.getType() == OperationType.REVERSAL) {
            throw new IllegalStateException("Cannot reverse a REVERSAL operation.");
        }

        // 1. Mark original as REVERSED
        originalOp.setStatus(OperationStatus.REVERSED);
        operationRepository.save(originalOp);

        // 2. Adjust account balances
        Account fromAccount = originalOp.getFromAccount();
        Account toAccount = originalOp.getToAccount();

        switch (originalOp.getType()) {
            case CHARGE:
            case WITHDRAWAL:
                if (fromAccount != null) {
                    fromAccount.setBalance(fromAccount.getBalance().add(originalOp.getAmount()));
                    accountRepository.save(fromAccount);
                }
                break;
            case DEPOSIT:
                if (toAccount != null) {
                    toAccount.setBalance(toAccount.getBalance().subtract(originalOp.getAmount()));
                    accountRepository.save(toAccount);
                }
                break;
            case TRANSFER:
                if (fromAccount != null) {
                    fromAccount.setBalance(fromAccount.getBalance().add(originalOp.getAmount()));
                    accountRepository.save(fromAccount);
                }
                if (toAccount != null) {
                    toAccount.setBalance(toAccount.getBalance().subtract(originalOp.getAmount()));
                    accountRepository.save(toAccount);
                }
                break;
            default:
                break;
        }

        // 3. Create the compensating REVERSAL operation
        Operation reversalOp = new Operation(
                OperationType.REVERSAL,
                OperationStatus.APPLIED,
                originalOp.getAmount(),
                fromAccount,
                toAccount,
                originalOp
        );
        Operation savedReversalOp = operationRepository.save(reversalOp);

        // 4. Create compensating registry entries
        // We look at the original registries and create inverted ones
        List<Registry> originalRegistries = registryRepository.findByOperationId(originalOp.getId());
        List<Registry> reversalRegistries = new ArrayList<>();

        for (Registry reg : originalRegistries) {
            DirectionCode inverseDirection = (reg.getDirection() == DirectionCode.DEBIT)
                    ? DirectionCode.CREDIT : DirectionCode.DEBIT;

            reversalRegistries.add(buildRegistry(
                    savedReversalOp,
                    reg.getAccount(),
                    inverseDirection,
                    reg.getAmount()
            ));
        }
        registryRepository.saveAll(reversalRegistries);

        return toResponseDTO(savedReversalOp, reversalRegistries);
    }

    // ── Builders & Mappers ────────────────────────────────────────────────────

    /**
     * Resolves account by account_number. Validates ACTIVE status.
     */
    private Account findActiveAccountByNumber(String accountNumber) {
        Account account = findAccountByNumberOrThrow(accountNumber);
        if (account.getStatus() != AccountStatus.ACTIVE) {
            throw new AccountInactiveException(accountNumber);
        }
        return account;
    }

    private Account findAccountByNumberOrThrow(String accountNumber) {
        return accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Account not found with account number: " + accountNumber));
    }

    private Operation buildOperation(OperationType type, BigDecimal amount,
                                     Account fromAccount, Account toAccount) {
        Operation op = new Operation();
        op.setType(type);
        op.setStatus(OperationStatus.APPLIED);
        op.setAmount(amount);
        op.setFromAccount(fromAccount);
        op.setToAccount(toAccount);
        return op;
    }

    private Registry buildRegistry(Operation operation, Account account,
                                   DirectionCode direction, BigDecimal amount) {
        Registry registry = new Registry();
        registry.setOperation(operation);
        registry.setAccount(account);
        registry.setDirection(direction);
        registry.setAmount(amount);
        return registry;
    }

    private OperationResponseDTO toResponseDTO(Operation op) {
        return toResponseDTO(op, registryRepository.findByOperationId(op.getId()));
    }

    private OperationResponseDTO toResponseDTO(Operation op, List<Registry> entries) {
        List<RegistryResponseDTO> registryDTOs = entries.stream()
                .map(r -> new RegistryResponseDTO(
                        r.getId(),
                        op.getId(),
                        r.getAccount().getAccountNumber(),
                        r.getDirection(),
                        r.getAmount(),
                        r.getCreatedAt()
                ))
                .collect(Collectors.toList());

        return new OperationResponseDTO(
                op.getId(),
                op.getType(),
                op.getStatus(),
                op.getAmount(),
                op.getFromAccount() != null ? op.getFromAccount().getAccountNumber() : null,
                op.getToAccount()   != null ? op.getToAccount().getAccountNumber()   : null,
                op.getReversalOperation() != null ? op.getReversalOperation().getId() : null,
                op.getCreatedAt(),
                op.getUpdatedAt(),
                registryDTOs
        );
    }
}
