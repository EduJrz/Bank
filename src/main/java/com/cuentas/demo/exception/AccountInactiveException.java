package com.cuentas.demo.exception;

import com.cuentas.demo.util.MessageConstants;

public class AccountInactiveException extends RuntimeException {

    public AccountInactiveException(String accountNumber) {
        super(MessageConstants.MSG_ACCOUNT_INACTIVE + accountNumber);
    }
}
