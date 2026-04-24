package com.cuentas.demo.entity;

import com.cuentas.demo.entity.enums.AccountStatus;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.security.SecureRandom;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Entity
@Table(name = "account")
public class Account {

    private static final SecureRandom SECURE_RANDOM = new SecureRandom();

    @Id
    @Column(name = "id", length = 36, nullable = false, updatable = false)
    private String id;

    @Column(name = "account_number", nullable = false, unique = true, length = 500, updatable = false)
    private String accountNumber;

    @Column(name = "first_name", nullable = false, length = 100)
    private String firstName;

    @Column(name = "last_name", nullable = false, length = 100)
    private String lastName;

    @Column(name = "middle_name", length = 100)
    private String middleName;

    @Column(name = "email", nullable = false, unique = true, length = 150)
    private String email;

    @Column(name = "phone", length = 20)
    private String phone;


    @Column(name = "balance", nullable = false, precision = 15, scale = 2)
    private BigDecimal balance = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 10)
    private AccountStatus status = AccountStatus.ACTIVE;

    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // Relationships

    @JsonIgnore
    @OneToMany(mappedBy = "fromAccount", fetch = FetchType.LAZY)
    private List<Operation> outgoingOperations = new ArrayList<>();

    @JsonIgnore
    @OneToMany(mappedBy = "toAccount", fetch = FetchType.LAZY)
    private List<Operation> incomingOperations = new ArrayList<>();

    @JsonIgnore
    @OneToMany(mappedBy = "account", fetch = FetchType.LAZY)
    private List<Registry> registries = new ArrayList<>();

    @PrePersist
    protected void onCreate() {
        if (this.id == null || this.id.isBlank()) {
            this.id = UUID.randomUUID().toString();
        }
        if (this.accountNumber == null || this.accountNumber.isBlank()) {
            this.accountNumber = generateAccountNumber();
        }
        this.createdAt = LocalDateTime.now();
        this.updatedAt = LocalDateTime.now();
    }

    private String generateAccountNumber() {
        // Format: ACC + 10 random digits
        long random = (long)(SECURE_RANDOM.nextDouble() * 9_000_000_000L) + 1_000_000_000L;
        return "ACC" + random;
    }

    @PreUpdate
    protected void onUpdate() {
        this.updatedAt = LocalDateTime.now();
    }

    public Account() {}

    public Account(String firstName, String lastName, String middleName,
                   String email, String phone,
                   BigDecimal balance, AccountStatus status) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.middleName = middleName;
        this.email = email;
        this.phone = phone;
        this.balance = balance;
        this.status = status;
    }

}
