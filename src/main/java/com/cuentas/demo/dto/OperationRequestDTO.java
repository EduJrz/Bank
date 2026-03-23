package com.cuentas.demo.dto;

import com.cuentas.demo.entity.enums.OperationType;

import java.math.BigDecimal;

/**
 * Request DTO for creating a banking operation (deposit, withdrawal, transfer).
 * <ul>
 *   <li>DEPOSIT    → toAccountId required, fromAccountId null</li>
 *   <li>WITHDRAWAL → fromAccountId required, toAccountId null</li>
 *   <li>TRANSFER   → both fromAccountId and toAccountId required</li>
 * </ul>
 * All amounts are implicitly in MXN.
 */
public class OperationRequestDTO {

    private OperationType type;
    private BigDecimal amount;
    private String fromAccountId;
    private String toAccountId;

    public OperationRequestDTO() {}

    public OperationRequestDTO(OperationType type, BigDecimal amount,
                               String fromAccountId, String toAccountId) {
        this.type = type;
        this.amount = amount;
        this.fromAccountId = fromAccountId;
        this.toAccountId = toAccountId;
    }

    public OperationType getType() { return type; }
    public void setType(OperationType type) { this.type = type; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public String getFromAccountId() { return fromAccountId; }
    public void setFromAccountId(String fromAccountId) { this.fromAccountId = fromAccountId; }

    public String getToAccountId() { return toAccountId; }
    public void setToAccountId(String toAccountId) { this.toAccountId = toAccountId; }
}
