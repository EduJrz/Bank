package com.cuentas.demo.service;

import com.cuentas.demo.dto.AccountRequestDTO;
import com.cuentas.demo.dto.AccountResponseDTO;
import com.cuentas.demo.entity.enums.AccountStatus;

import java.util.List;

public interface AccountService {

    AccountResponseDTO createAccount(AccountRequestDTO request);

    /** Look up by UUID id */
    AccountResponseDTO getAccountById(String id);

    List<AccountResponseDTO> getAllAccounts();

    AccountResponseDTO updateAccount(String id, AccountRequestDTO request);

    AccountResponseDTO changeStatus(String id, AccountStatus status);
}
