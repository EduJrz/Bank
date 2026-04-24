package com.cuentas.demo.dto;

import com.cuentas.demo.entity.enums.OperationStatus;
import com.cuentas.demo.entity.enums.OperationType;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;

class OperationResponseDTOTest {

    @Test
    void testLombokFeatures() {
        OperationResponseDTO dto = new OperationResponseDTO();
        dto.setId("id");
        dto.setType(OperationType.TRANSFER);
        dto.setStatus(OperationStatus.APPLIED);
        dto.setAmount(BigDecimal.TEN);
        dto.setFromAccountId("ACC1");
        dto.setToAccountId("ACC2");
        dto.setCreatedAt(LocalDateTime.MIN);
        dto.setUpdatedAt(LocalDateTime.MAX);
        dto.setReversalOperationId("op-rev");

        assertEquals("id", dto.getId());
        assertEquals(OperationType.TRANSFER, dto.getType());
        assertNotNull(dto.toString());
        assertDoesNotThrow(dto::hashCode);
    }
}
