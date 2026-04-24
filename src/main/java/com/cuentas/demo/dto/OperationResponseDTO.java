package com.cuentas.demo.dto;

import com.cuentas.demo.entity.enums.OperationStatus;
import com.cuentas.demo.entity.enums.OperationType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class OperationResponseDTO {
    private String id;
    private OperationType type;
    private OperationStatus status;
    private BigDecimal amount;
    private String fromAccountId;
    private String toAccountId;
    private String reversalOperationId;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    private List<RegistryResponseDTO> registries;
}
