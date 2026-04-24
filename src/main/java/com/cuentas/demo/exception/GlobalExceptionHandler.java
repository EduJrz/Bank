package com.cuentas.demo.exception;

import com.cuentas.demo.util.MessageConstants;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

import java.util.LinkedHashMap;
import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<Map<String, Object>> handleResourceNotFound(ResourceNotFoundException ex) {
        return buildErrorResponse(HttpStatus.NOT_FOUND, MessageConstants.TYPE_BUSINESS_ERROR, ex.getMessage(), MessageConstants.ACTION_VERIFY_INFO);
    }

    @ExceptionHandler(AccountInactiveException.class)
    public ResponseEntity<Map<String, Object>> handleAccountInactive(AccountInactiveException ex) {
        return buildErrorResponse(HttpStatus.CONFLICT, MessageConstants.TYPE_BUSINESS_ERROR, ex.getMessage(), MessageConstants.ACTION_CONTACT_SUPPORT);
    }

    @ExceptionHandler(InsufficientFundsException.class)
    public ResponseEntity<Map<String, Object>> handleInsufficientFunds(InsufficientFundsException ex) {
        return buildErrorResponse(HttpStatus.BAD_REQUEST, MessageConstants.TYPE_BUSINESS_ERROR, ex.getMessage(), MessageConstants.ACTION_CHECK_BALANCE);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, Object>> handleIllegalArgument(IllegalArgumentException ex) {
        return buildErrorResponse(HttpStatus.BAD_REQUEST, MessageConstants.TYPE_BUSINESS_ERROR, ex.getMessage(), MessageConstants.ACTION_INVALID_DATA);
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, Object>> handleGenericException(Exception ex) {
        // [CENSORED] Logeamos la excepción secreta internamente para visualización del Dev (consola)
        org.slf4j.LoggerFactory.getLogger(GlobalExceptionHandler.class)
                .error(MessageConstants.LOG_CRITICAL_500, ex);

        // Devolvemos el Custom Body ciego al cliente (Hacker)
        return buildErrorResponse(HttpStatus.INTERNAL_SERVER_ERROR, MessageConstants.TYPE_SYSTEM_ERROR, 
                MessageConstants.MSG_SYSTEM_ERROR, MessageConstants.ACTION_TRY_LATER);
    }

    private ResponseEntity<Map<String, Object>> buildErrorResponse(HttpStatus status, String type, String message, String action) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("type", type);
        body.put("message", message);
        body.put("action", action);
        return new ResponseEntity<>(body, status);
    }
}
