package com.cuentas.demo.repository;

import com.cuentas.demo.entity.Account;
import com.cuentas.demo.entity.enums.AccountStatus;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class AccountRepositoryTest {

    @Autowired
    private AccountRepository accountRepository;

    @Test
    void testCustomQueries() {
        String accNum = "ACC-" + UUID.randomUUID().toString().substring(0, 8);
        String email = accNum + "@mail.com";

        Account account = new Account();
        account.setAccountNumber(accNum);
        account.setEmail(email);
        account.setFirstName("Test");
        account.setLastName("User");
        account.setStatus(AccountStatus.ACTIVE);
        account.setBalance(BigDecimal.ZERO);
        accountRepository.save(account);

        assertTrue(accountRepository.findById(account.getId()).isPresent());
        assertTrue(accountRepository.findByEmail(email).isPresent());
        assertTrue(accountRepository.existsByAccountNumber(accNum));
        assertTrue(accountRepository.existsByEmail(email));
        assertFalse(accountRepository.findByStatus(AccountStatus.ACTIVE).isEmpty());
    }
}
