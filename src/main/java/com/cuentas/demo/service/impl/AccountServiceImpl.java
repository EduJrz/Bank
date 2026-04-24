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
import java.security.SecureRandom;
import java.util.List;

@Service
public class AccountServiceImpl implements AccountService {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();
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

        // Generate account number
        String rawNumber = "ACC" + ((long)(SECURE_RANDOM.nextDouble() * 9_000_000_000L) + 1_000_000_000L);
        account.setAccountNumber(rawNumber);

        return toResponseDTO(accountRepository.save(account));
    }

    @Override
    @Transactional(readOnly = true)
    public AccountResponseDTO getAccountById(String id) {
        return toResponseDTO(findByIdOrThrow(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<AccountResponseDTO> getAllAccounts() {
        return accountRepository.findAll()
                .stream()
                .map(this::toResponseDTO)
                .toList();
    }

    @Override
    @Transactional
    public AccountResponseDTO updateAccount(String id, AccountRequestDTO request) {
        Account account = findByIdOrThrow(id);
        account.setFirstName(request.getFirstName());
        account.setLastName(request.getLastName());
        account.setMiddleName(request.getMiddleName());
        account.setEmail(request.getEmail());
        account.setPhone(request.getPhone());
        return toResponseDTO(accountRepository.save(account));
    }

    @Override
    @Transactional
    public AccountResponseDTO changeStatus(String id, AccountStatus status) {
        Account account = findByIdOrThrow(id);
        account.setStatus(status);
        return toResponseDTO(accountRepository.save(account));
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private Account findByIdOrThrow(String id) {
        return accountRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Account not found with ID: " + id));
    }

    private AccountResponseDTO toResponseDTO(Account account) {
        return AccountResponseDTO.builder()
                .id(account.getId())
                .accountNumber(account.getAccountNumber())
                .firstName(account.getFirstName())
                .lastName(account.getLastName())
                .middleName(account.getMiddleName())
                .email(account.getEmail())
                .phone(account.getPhone())
                .balance(account.getBalance())
                .status(account.getStatus())
                .createdAt(account.getCreatedAt())
                .updatedAt(account.getUpdatedAt())
                .build();
    }
}
