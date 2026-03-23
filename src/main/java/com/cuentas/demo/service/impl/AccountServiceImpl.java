package com.cuentas.demo.service.impl;

import com.cuentas.demo.dto.AccountRequestDTO;
import com.cuentas.demo.dto.AccountResponseDTO;
import com.cuentas.demo.entity.Account;
import com.cuentas.demo.entity.enums.AccountStatus;
import com.cuentas.demo.exception.ResourceNotFoundException;
import com.cuentas.demo.repository.AccountRepository;
import com.cuentas.demo.service.AccountService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class AccountServiceImpl implements AccountService {

    private final AccountRepository accountRepository;

    public AccountServiceImpl(AccountRepository accountRepository) {
        this.accountRepository = accountRepository;
    }

    @Override
    @Transactional
    public AccountResponseDTO createAccount(AccountRequestDTO request) {
        Account account = new Account();
        account.setFirstName(request.getFirstName());
        account.setLastName(request.getLastName());
        account.setMiddleName(request.getMiddleName());
        account.setEmail(request.getEmail());
        account.setPhone(request.getPhone());
        account.setBalance(request.getBalance() != null ? request.getBalance() : BigDecimal.ZERO);
        account.setStatus(AccountStatus.ACTIVE);
        // accountNumber is auto-generated in @PrePersist

        return toResponseDTO(accountRepository.save(account));
    }

    @Override
    @Transactional(readOnly = true)
    public AccountResponseDTO getAccountByNumber(String accountNumber) {
        return toResponseDTO(findOrThrow(accountNumber));
    }

    @Override
    @Transactional(readOnly = true)
    public List<AccountResponseDTO> getAllAccounts() {
        return accountRepository.findAll()
                .stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public AccountResponseDTO updateAccount(String accountNumber, AccountRequestDTO request) {
        Account account = findOrThrow(accountNumber);
        account.setFirstName(request.getFirstName());
        account.setLastName(request.getLastName());
        account.setMiddleName(request.getMiddleName());
        account.setEmail(request.getEmail());
        account.setPhone(request.getPhone());
        return toResponseDTO(accountRepository.save(account));
    }

    @Override
    @Transactional
    public AccountResponseDTO changeStatus(String accountNumber, AccountStatus status) {
        Account account = findOrThrow(accountNumber);
        account.setStatus(status);
        return toResponseDTO(accountRepository.save(account));
    }

    @Override
    @Transactional
    public void deleteAccount(String accountNumber) {
        Account account = findOrThrow(accountNumber);
        account.setStatus(AccountStatus.INACTIVE);
        accountRepository.save(account);
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    /** Resolves account by account_number (the public-facing identifier). */
    private Account findOrThrow(String accountNumber) {
        return accountRepository.findByAccountNumber(accountNumber)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Account not found with account number: " + accountNumber));
    }

    private AccountResponseDTO toResponseDTO(Account account) {
        return new AccountResponseDTO(
                account.getId(),
                account.getAccountNumber(),
                account.getFirstName(),
                account.getLastName(),
                account.getMiddleName(),
                account.getEmail(),
                account.getPhone(),
                account.getBalance(),
                account.getStatus(),
                account.getCreatedAt(),
                account.getUpdatedAt()
        );
    }
}
