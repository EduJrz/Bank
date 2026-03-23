package com.cuentas.demo.repository;

import com.cuentas.demo.entity.Account;
import com.cuentas.demo.entity.enums.AccountStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface AccountRepository extends JpaRepository<Account, String> {

    Optional<Account> findByAccountNumber(String accountNumber);

    Optional<Account> findByEmail(String email);

    boolean existsByAccountNumber(String accountNumber);

    boolean existsByEmail(String email);

    List<Account> findByStatus(AccountStatus status);
}
