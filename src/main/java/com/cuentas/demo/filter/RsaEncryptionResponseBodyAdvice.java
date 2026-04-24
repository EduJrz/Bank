package com.cuentas.demo.filter;

import com.cuentas.demo.util.JWEUtil;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.MethodParameter;
import org.springframework.http.MediaType;
import org.springframework.http.converter.HttpMessageConverter;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseBodyAdvice;

import java.util.HashMap;
import java.util.Map;

@ControllerAdvice(basePackages = "com.cuentas.demo.controller")
public class RsaEncryptionResponseBodyAdvice implements ResponseBodyAdvice<Object> {

    private static final Logger log = LoggerFactory.getLogger(RsaEncryptionResponseBodyAdvice.class);

    private final JWEUtil jweUtil;
    private final ObjectMapper objectMapper;

    // Inyección de dependencias administradas por Spring
    public RsaEncryptionResponseBodyAdvice(JWEUtil jweUtil) {
        this.jweUtil = jweUtil;
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new com.fasterxml.jackson.datatype.jsr310.JavaTimeModule());
        this.objectMapper.disable(com.fasterxml.jackson.databind.SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }

    @Override
    public boolean supports(MethodParameter returnType, Class<? extends HttpMessageConverter<?>> converterType) {
        // Se ejecuta en todas las respuestas de los controladores de 'com.cuentas.demo.controller'
        return true;
    }

    @Override
    public Object beforeBodyWrite(Object body, MethodParameter returnType, MediaType selectedContentType,
                                  Class<? extends HttpMessageConverter<?>> selectedConverterType,
                                  ServerHttpRequest request, ServerHttpResponse response) {

        // Evitar doble encriptación o fallos si el body viene vacío/nulo
        if (body == null || (body instanceof Map && ((Map<?, ?>) body).containsKey("encrypted"))) {
            return body;
        }

        try {
            // 1. Convertimos el objeto original (Ej: DTO de Cuenta o JSON limpio) a texto
            String plainJsonResponse = (body instanceof String s) ? s : objectMapper.writeValueAsString(body);
            String jweToken = jweUtil.encrypt(plainJsonResponse);
            log.info("[Pago E2E] Respuesta cifrada en JWE. Devolviendo al Gateway.");

            Map<String, String> encryptedResponse = new HashMap<>();
            encryptedResponse.put("encrypted", jweToken);

            return encryptedResponse;

        } catch (JsonProcessingException e) {
            throw new IllegalStateException("Error encriptando la respuesta dinámica", e);
        }
    }
}
