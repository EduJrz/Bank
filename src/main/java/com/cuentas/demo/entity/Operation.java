package com.cuentas.demo.entity;

import com.cuentas.demo.entity.enums.OperationStatus;
import com.cuentas.demo.entity.enums.OperationType;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "bank_operation")
public class Operation {

    @Id
    @Column(name = "id", length = 36, nullable = false, updatable = false)
    private String id;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 15)
    private OperationType type;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 10)
    private OperationStatus status = OperationStatus.APPLIED;


    @Column(name = "amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal amount;

    /**
     * Null for DEPOSIT operations (no source account).
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "from_account_id", nullable = true,
            foreignKey = @ForeignKey(name = "fk_operation_from_account"))
    private Account fromAccount;

    /**
     * Null for WITHDRAWAL operations (no destination account).
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "to_account_id", nullable = true,
            foreignKey = @ForeignKey(name = "fk_operation_to_account"))
    private Account toAccount;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    /**
     * For REVERSAL operations: the original operation that was annulled.
     * Null for all other operation types.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reversal_operation_id", nullable = true,
            foreignKey = @ForeignKey(name = "fk_operation_reversal"))
    private Operation reversalOperation;

    // ── Relationships ─────────────────────────────────────────────────────────

    @JsonIgnore
    @OneToMany(mappedBy = "operation", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    private List<Registry> registries = new ArrayList<>();

    // ── Lifecycle Callbacks ───────────────────────────────────────────────────

    @PrePersist
    protected void onCreate() {
        if (this.id == null || this.id.isBlank()) {
            this.id = UUID.randomUUID().toString();
        }
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public Operation() {}

    public Operation(OperationType type, OperationStatus status,
                     BigDecimal amount, Account fromAccount, Account toAccount) {
        this.type = type;
        this.status = status;
        this.amount = amount;
        this.fromAccount = fromAccount;
        this.toAccount = toAccount;
    }

    public Operation(OperationType type, OperationStatus status,
                     BigDecimal amount, Account fromAccount, Account toAccount,
                     Operation reversalOperation) {
        this(type, status, amount, fromAccount, toAccount);
        this.reversalOperation = reversalOperation;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public OperationType getType() { return type; }
    public void setType(OperationType type) { this.type = type; }

    public OperationStatus getStatus() { return status; }
    public void setStatus(OperationStatus status) { this.status = status; }

    public BigDecimal getAmount() { return amount; }
    public void setAmount(BigDecimal amount) { this.amount = amount; }

    public Account getFromAccount() { return fromAccount; }
    public void setFromAccount(Account fromAccount) { this.fromAccount = fromAccount; }

    public Account getToAccount() { return toAccount; }
    public void setToAccount(Account toAccount) { this.toAccount = toAccount; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    public LocalDateTime getUpdatedAt() { return updatedAt; }
    public void setUpdatedAt(LocalDateTime updatedAt) { this.updatedAt = updatedAt; }

    public Operation getReversalOperation() { return reversalOperation; }
    public void setReversalOperation(Operation reversalOperation) { this.reversalOperation = reversalOperation; }

    public List<Registry> getRegistries() { return registries; }
    public void setRegistries(List<Registry> registries) { this.registries = registries; }
}
