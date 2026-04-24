package com.cuentas.demo.entity;

import com.cuentas.demo.entity.enums.OperationStatus;
import com.cuentas.demo.entity.enums.OperationType;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;

class OperationTest {

    @Test
    void testConstructorsAndLifecycle() {
        Account from = new Account();
        Account to = new Account();
        
        Operation op = new Operation(OperationType.TRANSFER, OperationStatus.APPLIED, BigDecimal.TEN, from, to);
        assertEquals(OperationType.TRANSFER, op.getType());
        assertEquals(OperationStatus.APPLIED, op.getStatus());
        assertEquals(BigDecimal.TEN, op.getAmount());
        assertEquals(from, op.getFromAccount());
        assertEquals(to, op.getToAccount());
        
        // Callbacks
        op.onCreate();
        assertNotNull(op.getId());
        assertNotNull(op.getCreatedAt());
        assertNotNull(op.getUpdatedAt());
        
        op.onUpdate();
        assertNotNull(op.getUpdatedAt());
        
        // Empty constructor
        Operation emptyOp = new Operation();
        assertNull(emptyOp.getId());
        
        // Reversal constructor
        Operation reversalOp = new Operation(OperationType.REVERSAL, OperationStatus.APPLIED, BigDecimal.TEN, from, to, op);
        assertEquals(op, reversalOp.getReversalOperation());
        
        // Test ID not overwritten on repeated onCreate
        reversalOp.setId("reversal-123");
        reversalOp.onCreate();
        assertEquals("reversal-123", reversalOp.getId());
    }
}
