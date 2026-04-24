package com.cuentas.demo.dto;

import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;

class AccountRequestDTOTest {

    @Test
    void testLombokFeatures() {
        AccountRequestDTO dto = new AccountRequestDTO();
        dto.setFirstName("Test");
        dto.setLastName("User");
        dto.setEmail("test@email.com");
        dto.setPhone("1234");
        dto.setBalance(BigDecimal.TEN);

        assertEquals("Test", dto.getFirstName());
        assertEquals("User", dto.getLastName());
        assertEquals("test@email.com", dto.getEmail());
        assertEquals("1234", dto.getPhone());
        assertEquals(BigDecimal.TEN, dto.getBalance());

        assertNotNull(dto.toString());
        assertDoesNotThrow(dto::hashCode);
        
        AccountRequestDTO dto2 = new AccountRequestDTO();
        dto2.setFirstName("Test");
        dto2.setLastName("User");
        dto2.setEmail("test@email.com");
        dto2.setPhone("1234");
        dto2.setBalance(BigDecimal.TEN);
        
        assertEquals(dto, dto2);
    }
}
