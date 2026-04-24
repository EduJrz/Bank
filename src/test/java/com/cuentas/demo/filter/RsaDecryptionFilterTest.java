package com.cuentas.demo.filter;

import com.cuentas.demo.util.JWEUtil;
import jakarta.servlet.ServletException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class RsaDecryptionFilterTest {

    @Mock
    private JWEUtil jweUtil;

    @InjectMocks
    private RsaDecryptionFilter filter;

    private MockHttpServletRequest request;
    private MockHttpServletResponse response;
    private MockFilterChain filterChain;

    @BeforeEach
    void setUp() {
        request = new MockHttpServletRequest();
        response = new MockHttpServletResponse();
        filterChain = new MockFilterChain();
    }

    @Test
    void doFilterInternal_ShouldDecryptEncryptedBody() throws ServletException, IOException {
        request.setMethod("POST");
        request.setRequestURI("/api/test");
        request.setContent("{\"encrypted\":\"some_jwe_token\"}".getBytes());

        when(jweUtil.decrypt("some_jwe_token")).thenReturn("{\"decrypted\":\"success\"}");

        filter.doFilterInternal(request, response, filterChain);

        jakarta.servlet.ServletRequest passedRequest = filterChain.getRequest();
        assertInstanceOf(CachedBodyHttpServletRequest.class, passedRequest);
        String passedBody = new String(passedRequest.getInputStream().readAllBytes());
        assertEquals("{\"decrypted\":\"success\"}", passedBody);
    }

    @Test
    void doFilterInternal_ShouldContinue_WhenNotApiRoute() throws ServletException, IOException {
        request.setMethod("POST");
        request.setRequestURI("/public/test");

        filter.doFilterInternal(request, response, filterChain);

        verifyNoInteractions(jweUtil);
        assertFalse(filterChain.getRequest() instanceof CachedBodyHttpServletRequest);
    }

    @Test
    void doFilterInternal_ShouldReturnBadRequest_WhenDecryptionFails() throws ServletException, IOException {
        request.setMethod("POST");
        request.setRequestURI("/api/test");
        request.setContent("{\"encrypted\":\"bad_token\"}".getBytes());

        when(jweUtil.decrypt("bad_token")).thenThrow(new RuntimeException("Decryption logic failed"));

        filter.doFilterInternal(request, response, filterChain);

        assertEquals(400, response.getStatus());
        assertTrue(response.getErrorMessage().contains("Invalid Encrypted Payload: Decryption logic failed"));
    }
    
    @Test
    void doFilterInternal_ShouldContinueWithOriginalBody_WhenNoEncryptedField() throws ServletException, IOException {
        request.setMethod("PUT");
        request.setRequestURI("/api/test");
        String originalData = "{\"normal\":\"data\"}";
        request.setContent(originalData.getBytes());

        filter.doFilterInternal(request, response, filterChain);

        verifyNoInteractions(jweUtil);
        jakarta.servlet.ServletRequest passedRequest = filterChain.getRequest();
        assertInstanceOf(CachedBodyHttpServletRequest.class, passedRequest);
        String passedBody = new String(passedRequest.getInputStream().readAllBytes());
        assertEquals(originalData, passedBody);
    }
}
