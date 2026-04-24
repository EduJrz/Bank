package com.cuentas.demo.entity;

import com.cuentas.demo.entity.enums.AccountStatus;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;

class AccountTest {

    @Test
    void testEntityConstructorsAndLifecycle() {
        // Test parameterized constructor
        Account account = new Account("Juan", "Perez", "Gomez", "juan@test.com", "123456", BigDecimal.TEN, AccountStatus.ACTIVE);
        
        assertEquals("Juan", account.getFirstName());
        assertEquals("Perez", account.getLastName());
        assertEquals("Gomez", account.getMiddleName());
        assertEquals("juan@test.com", account.getEmail());
        assertEquals("123456", account.getPhone());
        assertEquals(BigDecimal.TEN, account.getBalance());
        assertEquals(AccountStatus.ACTIVE, account.getStatus());
        
        // Test onCreate (generates ID, Account number, createdAt, updatedAt)
        assertNull(account.getId());
        assertNull(account.getAccountNumber());
        assertNull(account.getCreatedAt());
        assertNull(account.getUpdatedAt());
        
        account.onCreate();
        
        assertNotNull(account.getId());
        assertNotNull(account.getAccountNumber());
        assertTrue(account.getAccountNumber().startsWith("ACC"));
        assertNotNull(account.getCreatedAt());
        assertNotNull(account.getUpdatedAt());
        
        // test onUpdate
        account.onUpdate();
        assertNotNull(account.getUpdatedAt());
        
        // Test that onCreate does not overwrite existing IDs
        String existingId = "custom-id-123";
        String existingNumber = "ACC-CUSTOM";
        account.setId(existingId);
        account.setAccountNumber(existingNumber);
        
        account.onCreate();
        assertEquals(existingId, account.getId());
        assertEquals(existingNumber, account.getAccountNumber());
        
        // Test empty constructor
        Account emptyAccount = new Account();
        assertNull(emptyAccount.getFirstName());
    }
}
