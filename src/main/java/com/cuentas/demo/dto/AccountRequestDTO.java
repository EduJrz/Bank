package com.cuentas.demo.dto;

import java.math.BigDecimal;

public class AccountRequestDTO {

    private String firstName;
    private String lastName;
    private String middleName;
    private String email;
    private String phone;
    private BigDecimal balance;

    public AccountRequestDTO() {}

    public AccountRequestDTO(String firstName, String lastName, String middleName,
                             String email, String phone, BigDecimal balance) {
        this.firstName = firstName;
        this.lastName = lastName;
        this.middleName = middleName;
        this.email = email;
        this.phone = phone;
        this.balance = balance;
    }

    public String getFirstName() { return firstName; }
    public void setFirstName(String firstName) { this.firstName = firstName; }

    public String getLastName() { return lastName; }
    public void setLastName(String lastName) { this.lastName = lastName; }

    public String getMiddleName() { return middleName; }
    public void setMiddleName(String middleName) { this.middleName = middleName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public BigDecimal getBalance() { return balance; }
    public void setBalance(BigDecimal balance) { this.balance = balance; }
}
