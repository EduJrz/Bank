package com.cuentas.demo.util;

public final class MessageConstants {

    private MessageConstants() {
        // SonarQube best practice: hide the implicit public constructor for utility classes
    }

    // Exception Messages
    public static final String MSG_ACCOUNT_INACTIVE = "Account is inactive and cannot perform transactions: ";
    public static final String MSG_INSUFFICIENT_FUNDS_REQ = "Insufficient funds. Requested: ";
    public static final String MSG_INSUFFICIENT_FUNDS_BAL = ", Available balance: ";
    public static final String MSG_RESOURCE_NOT_FOUND_ID = " not found with id: ";

    // Types
    public static final String TYPE_BUSINESS_ERROR = "BUSINESS_ERROR";
    public static final String TYPE_SYSTEM_ERROR = "SYSTEM_ERROR";

    // Global Handler Actions
    public static final String ACTION_VERIFY_INFO = "Verifique la información proporcionada.";
    public static final String ACTION_CONTACT_SUPPORT = "Comuníquese con soporte para activar su cuenta.";
    public static final String ACTION_CHECK_BALANCE = "Revise su saldo disponible e intente de nuevo.";
    public static final String ACTION_INVALID_DATA = "Los datos enviados son inválidos.";
    public static final String ACTION_TRY_LATER = "Por favor, intente más tarde.";

    // Global Handler System Messages
    public static final String MSG_SYSTEM_ERROR = "En este momento no podemos procesar su solicitud.";
    
    // Logs
    public static final String LOG_CRITICAL_500 = "ALERTA CRÍTICA (Error 500 Interno): Excepción no manejada atrapada en GlobalExceptionHandler";
}
