package com.cuentas.demo.exception;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class GlobalExceptionHandlerTest {

    private GlobalExceptionHandler exceptionHandler;

    @BeforeEach
    void setUp() {
        exceptionHandler = new GlobalExceptionHandler();
    }

    @Test
    void handleResourceNotFound_Returns404() {
        ResourceNotFoundException ex = new ResourceNotFoundException("Not found message");
        ResponseEntity<Map<String, Object>> response = exceptionHandler.handleResourceNotFound(ex);

        assertEquals(HttpStatus.NOT_FOUND, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Not found message", response.getBody().get("message"));
        assertTrue(response.getBody().containsKey("action"));
    }

    @Test
    void handleAccountInactive_Returns409() {
        AccountInactiveException ex = new AccountInactiveException("ACC123");
        ResponseEntity<Map<String, Object>> response = exceptionHandler.handleAccountInactive(ex);

        assertEquals(HttpStatus.CONFLICT, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(ex.getMessage(), response.getBody().get("message"));
    }

    @Test
    void handleInsufficientFunds_Returns400() {
        InsufficientFundsException ex = new InsufficientFundsException(
                new java.math.BigDecimal("100"), new java.math.BigDecimal("50"));
        ResponseEntity<Map<String, Object>> response = exceptionHandler.handleInsufficientFunds(ex);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals(ex.getMessage(), response.getBody().get("message"));
    }

    @Test
    void handleIllegalArgument_Returns400() {
        IllegalArgumentException ex = new IllegalArgumentException("Bad argument");
        ResponseEntity<Map<String, Object>> response = exceptionHandler.handleIllegalArgument(ex);

        assertEquals(HttpStatus.BAD_REQUEST, response.getStatusCode());
        assertNotNull(response.getBody());
        assertEquals("Bad argument", response.getBody().get("message"));
    }

    @Test
    void handleGenericException_Returns500() {
        Exception ex = new Exception("Generic error");
        ResponseEntity<Map<String, Object>> response = exceptionHandler.handleGenericException(ex);

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR, response.getStatusCode());
        assertNotNull(response.getBody());
        // El handler oculta el error real al cliente por seguridad — solo retorna mensaje genérico
        assertTrue(((String) response.getBody().get("message")).contains("no podemos procesar"));
    }
}
