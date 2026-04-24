package com.cuentas.demo.dto;

import com.cuentas.demo.entity.enums.OperationType;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;

class OperationRequestDTOTest {

    @Test
    void testLombokFeatures() {
        OperationRequestDTO dto = new OperationRequestDTO();
        dto.setType(OperationType.DEPOSIT);
        dto.setAmount(BigDecimal.TEN);
        dto.setFromAccountId("ACC1");
        dto.setToAccountId("ACC2");

        assertEquals(OperationType.DEPOSIT, dto.getType());
        assertEquals(BigDecimal.TEN, dto.getAmount());
        assertEquals("ACC1", dto.getFromAccountId());
        assertEquals("ACC2", dto.getToAccountId());

        assertNotNull(dto.toString());
        assertDoesNotThrow(dto::hashCode);
    }
}
