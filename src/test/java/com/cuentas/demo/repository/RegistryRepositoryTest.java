package com.cuentas.demo.repository;

import com.cuentas.demo.entity.Account;
import com.cuentas.demo.entity.Operation;
import com.cuentas.demo.entity.Registry;
import com.cuentas.demo.entity.enums.AccountStatus;
import com.cuentas.demo.entity.enums.DirectionCode;
import com.cuentas.demo.entity.enums.OperationStatus;
import com.cuentas.demo.entity.enums.OperationType;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertFalse;

@SpringBootTest
@Transactional
class RegistryRepositoryTest {

    @Autowired
    private RegistryRepository registryRepository;

    @Autowired
    private OperationRepository operationRepository;

    @Autowired
    private AccountRepository accountRepository;

    @Test
    void testCustomQueries() {
        String accNum = "ACC-" + UUID.randomUUID().toString().substring(0, 8);
        String email = accNum + "@mail.com";

        Account acc = new Account();
        acc.setAccountNumber(accNum);
        acc.setEmail(email);
        acc.setFirstName("Test");
        acc.setLastName("User");
        acc.setStatus(AccountStatus.ACTIVE);
        acc.setBalance(BigDecimal.ZERO);
        accountRepository.save(acc);

        Operation op = new Operation();
        op.setAmount(new BigDecimal("100"));
        op.setType(OperationType.DEPOSIT);
        op.setStatus(OperationStatus.APPLIED);
        op.setToAccount(acc);
        operationRepository.save(op);

        Registry reg = new Registry();
        reg.setAccount(acc);
        reg.setOperation(op);
        reg.setAmount(new BigDecimal("100"));
        reg.setDirection(DirectionCode.CREDIT);
        registryRepository.save(reg);

        assertFalse(registryRepository.findByAccountId(acc.getId()).isEmpty());
        assertFalse(registryRepository.findByOperationId(op.getId()).isEmpty());
        assertFalse(registryRepository.findByAccountIdAndDirection(acc.getId(), DirectionCode.CREDIT).isEmpty());
    }
}
