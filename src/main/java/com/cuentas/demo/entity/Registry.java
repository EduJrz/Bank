package com.cuentas.demo.entity;

import com.cuentas.demo.entity.enums.DirectionCode;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "registry")
public class Registry {

    @Id
    @Column(name = "id", length = 36, nullable = false, updatable = false)
    private String id;

    /**
     * The banking operation that originated this accounting entry.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "operation_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_registry_operation"))
    private Operation operation;

    /**
     * The account that this entry affects.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "account_id", nullable = false,
            foreignKey = @ForeignKey(name = "fk_registry_account"))
    private Account account;

    @Enumerated(EnumType.STRING)
    @Column(name = "direction", nullable = false, length = 6)
    private DirectionCode direction;

    @Column(name = "amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal amount;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    // ── Lifecycle Callbacks ───────────────────────────────────────────────────

    @PrePersist
    protected void onCreate() {
        if (this.id == null || this.id.isBlank()) {
            this.id = UUID.randomUUID().toString();
        }
        this.createdAt = LocalDateTime.now();
    }

    public Registry() {}

    public Registry(Operation operation, Account account,
                    DirectionCode direction, BigDecimal amount) {
        this.operation = operation;
        this.account = account;
        this.direction = direction;
        this.amount = amount;
    }

}
