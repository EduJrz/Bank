package com.cuentas.demo.dto;

import com.cuentas.demo.entity.enums.DirectionCode;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class RegistryResponseDTO {

    private String id;
    private String operationId;
    private String accountId;
    private DirectionCode direction;
    private BigDecimal amount;
    private LocalDateTime createdAt;

    public RegistryResponseDTO() {}

    public RegistryResponseDTO(String id, String operationId, String accountId,
                               DirectionCode direction, BigDecimal amount,
                               LocalDateTime createdAt) {
        this.id = id;
        this.operationId = operationId;
        this.accountId = accountId;
        this.direction = direction;
        this.amount = amount;
        this.createdAt = createdAt;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getOperationId() { return operationId; }
    public void setOperationId(String operationId) { this.operationId = operationId; }

    public String getAccountId() { return accountId; }
    public void setAccountId(String accountId) { this.accountId = accountId; }

    public DirectionCode getDirection() { return direction; }
    public void setDirection(DirectionCode direction) { this.direction = direction; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }
}
