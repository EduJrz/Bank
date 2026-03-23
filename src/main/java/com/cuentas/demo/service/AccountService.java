package com.cuentas.demo.service;

import com.cuentas.demo.dto.AccountRequestDTO;
import com.cuentas.demo.dto.AccountResponseDTO;
import com.cuentas.demo.entity.enums.AccountStatus;

import java.util.List;

public interface AccountService {

    AccountResponseDTO createAccount(AccountRequestDTO request);

    /** Look up by account number (e.g. "ACC1234567890") */
    AccountResponseDTO getAccountByNumber(String accountNumber);

    List<AccountResponseDTO> getAllAccounts();

    AccountResponseDTO updateAccount(String accountNumber, AccountRequestDTO request);

    AccountResponseDTO changeStatus(String accountNumber, AccountStatus status);

    void deleteAccount(String accountNumber);
}
