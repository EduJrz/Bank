package com.cuentas.demo.dto;

import com.cuentas.demo.entity.enums.OperationStatus;
import com.cuentas.demo.entity.enums.OperationType;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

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

    public OperationResponseDTO() {}

    public OperationResponseDTO(String id, OperationType type, OperationStatus status,
                                BigDecimal amount, String fromAccountId, String toAccountId,
                                String reversalOperationId,
                                LocalDateTime createdAt, LocalDateTime updatedAt,
                                List<RegistryResponseDTO> registries) {
        this.id = id;
        this.type = type;
        this.status = status;
        this.amount = amount;
        this.fromAccountId = fromAccountId;
        this.toAccountId = toAccountId;
        this.reversalOperationId = reversalOperationId;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.registries = registries;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public OperationType getType() { return type; }
    public void setType(OperationType type) { this.type = type; }

    public OperationStatus getStatus() { return status; }
    public void setStatus(OperationStatus status) { this.status = status; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public String getFromAccountId() { return fromAccountId; }
    public void setFromAccountId(String fromAccountId) { this.fromAccountId = fromAccountId; }

    public String getToAccountId() { return toAccountId; }
    public void setToAccountId(String toAccountId) { this.toAccountId = toAccountId; }

    public String getReversalOperationId() { return reversalOperationId; }
    public void setReversalOperationId(String reversalOperationId) { this.reversalOperationId = reversalOperationId; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public List<RegistryResponseDTO> getRegistries() { return registries; }
    public void setRegistries(List<RegistryResponseDTO> registries) { this.registries = registries; }
}
