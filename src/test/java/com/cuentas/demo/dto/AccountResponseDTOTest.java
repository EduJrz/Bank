package com.cuentas.demo.dto;

import com.cuentas.demo.entity.enums.AccountStatus;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import static org.junit.jupiter.api.Assertions.*;

class AccountResponseDTOTest {

    @Test
    void testLombokFeatures() {
        AccountResponseDTO dto = new AccountResponseDTO();
        dto.setId("id");
        dto.setAccountNumber("123");
        dto.setFirstName("Test");
        dto.setLastName("User");
        dto.setEmail("test@email.com");
        dto.setPhone("1234");
        dto.setBalance(BigDecimal.TEN);
        dto.setStatus(AccountStatus.ACTIVE);
        dto.setCreatedAt(LocalDateTime.MIN);
        dto.setUpdatedAt(LocalDateTime.MAX);

        assertEquals("id", dto.getId());
        assertEquals("123", dto.getAccountNumber());
        assertEquals("Test", dto.getFirstName());
        assertNotNull(dto.toString());
        assertDoesNotThrow(dto::hashCode);
    }
}
