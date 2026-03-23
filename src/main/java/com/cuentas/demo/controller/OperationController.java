package com.cuentas.demo.controller;

import com.cuentas.demo.dto.OperationRequestDTO;
import com.cuentas.demo.dto.OperationResponseDTO;
import com.cuentas.demo.service.OperationService;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/operations")
public class OperationController {

    private final OperationService operationService;

    public OperationController(OperationService operationService) {
        this.operationService = operationService;
    }

    /**
     * Unified endpoint for DEPOSIT, WITHDRAWAL, and TRANSFER.
     * fromAccountId and toAccountId must be account numbers (e.g. "ACC1234567890").
     */
    @PostMapping
    public ResponseEntity<OperationResponseDTO> execute(
            @RequestBody OperationRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(operationService.execute(request));
    }

    @GetMapping
    public ResponseEntity<List<OperationResponseDTO>> getAllOperations() {
        return ResponseEntity.ok(operationService.getAllOperations());
    }

    @GetMapping("/{id}")
    public ResponseEntity<OperationResponseDTO> getOperationById(@PathVariable String id) {
        return ResponseEntity.ok(operationService.getOperationById(id));
    }

    @GetMapping("/account/{accountNumber}")
    public ResponseEntity<List<OperationResponseDTO>> getOperationsByAccount(
            @PathVariable String accountNumber) {
        return ResponseEntity.ok(operationService.getOperationsByAccountNumber(accountNumber));
    }

    /**
     * Reverses (annuls) an existing APPLIED operation.
     */
    @PostMapping("/{id}/reverse")
    public ResponseEntity<OperationResponseDTO> reverseOperation(@PathVariable String id) {
        return ResponseEntity.status(HttpStatus.CREATED).body(operationService.reverse(id));
    }
}
