package com.cuentas.demo.exception;

import java.math.BigDecimal;

public class InsufficientFundsException extends RuntimeException {

    public InsufficientFundsException(BigDecimal requestedAmount, BigDecimal currentBalance) {
        super("Insufficient funds. Requested: " + requestedAmount
                + ", Available balance: " + currentBalance);
    }
}
