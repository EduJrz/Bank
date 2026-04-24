package com.cuentas.demo.exception;

import com.cuentas.demo.util.MessageConstants;
import java.math.BigDecimal;

public class InsufficientFundsException extends RuntimeException {

    public InsufficientFundsException(BigDecimal requestedAmount, BigDecimal currentBalance) {
        super(MessageConstants.MSG_INSUFFICIENT_FUNDS_REQ + requestedAmount
                + MessageConstants.MSG_INSUFFICIENT_FUNDS_BAL + currentBalance);
    }
}
