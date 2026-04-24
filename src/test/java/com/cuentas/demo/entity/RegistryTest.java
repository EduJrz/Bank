package com.cuentas.demo.entity;

import com.cuentas.demo.entity.enums.DirectionCode;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;

class RegistryTest {

    @Test
    void testConstructorsAndLifecycle() {
        Operation op = new Operation();
        Account acc = new Account();
        
        Registry reg = new Registry(op, acc, DirectionCode.CREDIT, BigDecimal.TEN);
        assertEquals(op, reg.getOperation());
        assertEquals(acc, reg.getAccount());
        assertEquals(DirectionCode.CREDIT, reg.getDirection());
        assertEquals(BigDecimal.TEN, reg.getAmount());
        
        // Callbacks
        reg.onCreate();
        assertNotNull(reg.getId());
        assertNotNull(reg.getCreatedAt());
        
        // Preservation of existing ID
        Registry existingReg = new Registry();
        existingReg.setId("existing-id");
        existingReg.onCreate();
        assertEquals("existing-id", existingReg.getId());
        
        Registry emptyReg = new Registry();
        assertNull(emptyReg.getId());
    }
}
