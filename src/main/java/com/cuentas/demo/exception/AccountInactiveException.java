package com.cuentas.demo.exception;

public class AccountInactiveException extends RuntimeException {

    public AccountInactiveException(String accountNumber) {
        super("Account is inactive and cannot perform transactions: " + accountNumber);
    }
}
