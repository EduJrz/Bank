package com.cuentas.demo.dto;

import com.cuentas.demo.entity.enums.DirectionCode;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;

class RegistryResponseDTOTest {

    @Test
    void testLombokFeatures() {
        RegistryResponseDTO dto = new RegistryResponseDTO();
        dto.setId("id");
        dto.setOperationId("op1");
        dto.setAccountId("acc1");
        dto.setDirection(DirectionCode.DEBIT);
        dto.setAmount(BigDecimal.TEN);
        dto.setCreatedAt(LocalDateTime.MIN);

        assertEquals("id", dto.getId());
        assertEquals(DirectionCode.DEBIT, dto.getDirection());
        assertNotNull(dto.toString());
        assertDoesNotThrow(dto::hashCode);
    }
}
