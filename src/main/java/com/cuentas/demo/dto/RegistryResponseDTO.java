package com.cuentas.demo.dto;

import com.cuentas.demo.entity.enums.DirectionCode;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class RegistryResponseDTO {
    private String id;
    private String operationId;
    private String accountId;
    private DirectionCode direction;
    private BigDecimal amount;
    private LocalDateTime createdAt;
}
