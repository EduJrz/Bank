package com.cuentas.demo.util;

public final class ConfigConstants {

    private ConfigConstants() {
        // SonarQube best practice: hide the implicit public constructor for utility classes
    }

    // Gateway Security properties
    public static final String MSG_GATEWAY_FORBIDDEN = "Forbidden: Direct access to this microservice is not allowed. Please use the API Gateway.";

    // Security Whitelisted Endpoints (Actuator, Swagger, Errors)
    public static final String[] PUBLIC_MATCHERS = {
            "/actuator/**",
            "/error",
            "/swagger-ui/**",
            "/v3/api-docs/**"
    };

}
