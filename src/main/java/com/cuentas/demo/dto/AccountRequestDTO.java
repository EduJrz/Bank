package com.cuentas.demo.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AccountRequestDTO {
    private String firstName;
    private String lastName;
    private String middleName;
    private String email;
    private String phone;
    private BigDecimal balance;
}
