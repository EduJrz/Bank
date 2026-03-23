package com.cuentas.demo.service;

import com.cuentas.demo.dto.OperationRequestDTO;
import com.cuentas.demo.dto.OperationResponseDTO;

import java.util.List;

public interface OperationService {

    /**
     * Executes a banking operation (DEPOSIT, WITHDRAWAL, or TRANSFER).
     * fromAccountId and toAccountId in the request are account_number values.
     */
    OperationResponseDTO execute(OperationRequestDTO request);

    OperationResponseDTO getOperationById(String id);

    List<OperationResponseDTO> getAllOperations();

    /** Returns all operations where the given account_number is origin or destination. */
    List<OperationResponseDTO> getOperationsByAccountNumber(String accountNumber);

    /**
     * Reverses (annuls) a previously APPLIED operation.
     * Marks original as REVERSED, creates a compensating REVERSAL operation,
     * and restores account balances.
     */
    OperationResponseDTO reverse(String operationId);
}
