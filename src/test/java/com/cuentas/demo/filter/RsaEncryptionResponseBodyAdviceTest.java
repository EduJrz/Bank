package com.cuentas.demo.filter;

import com.cuentas.demo.util.JWEUtil;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.core.MethodParameter;
import org.springframework.http.MediaType;
import org.springframework.http.server.ServerHttpRequest;
import org.springframework.http.server.ServerHttpResponse;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RsaEncryptionResponseBodyAdviceTest {

    @Mock
    private JWEUtil jweUtil;

    @InjectMocks
    private RsaEncryptionResponseBodyAdvice advice;

    @Mock
    private MethodParameter methodParameter;

    @Mock
    private ServerHttpRequest request;

    @Mock
    private ServerHttpResponse response;

    @Test
    void supports_ShouldAlwaysReturnTrue() {
        assertTrue(advice.supports(methodParameter, null));
    }

    @Test
    void beforeBodyWrite_ShouldEncryptStringBody() {
        String originalBody = "{\"clave\":\"valor\"}";
        when(jweUtil.encrypt(anyString())).thenReturn("jwe_token_result");

        Object result = advice.beforeBodyWrite(originalBody, methodParameter, MediaType.APPLICATION_JSON, null, request, response);

        assertTrue(result instanceof Map);
        Map<?, ?> resultMap = (Map<?, ?>) result;
        assertEquals("jwe_token_result", resultMap.get("encrypted"));
    }

    @Test
    void beforeBodyWrite_ShouldReturnNull_WhenBodyIsNull() {
        Object result = advice.beforeBodyWrite(null, methodParameter, MediaType.APPLICATION_JSON, null, request, response);
        assertNull(result);
    }

    @Test
    void beforeBodyWrite_ShouldReturnBody_WhenAlreadyEncrypted() {
        Map<String, String> existingBody = Map.of("encrypted", "existing_jwe");

        Object result = advice.beforeBodyWrite(existingBody, methodParameter, MediaType.APPLICATION_JSON, null, request, response);

        assertEquals(existingBody, result);
        verifyNoInteractions(jweUtil);
    }
}
