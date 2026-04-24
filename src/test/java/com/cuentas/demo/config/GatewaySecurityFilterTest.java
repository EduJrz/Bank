package com.cuentas.demo.config;

import jakarta.servlet.ServletException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockFilterChain;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.*;

class GatewaySecurityFilterTest {

    private final GatewaySecurityFilter filter = new GatewaySecurityFilter();

    @Test
    void doFilterInternal_ShouldContinue_WhenHeaderIsPresent() throws ServletException, IOException {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("X-Source", "gateway");
        MockHttpServletResponse response = new MockHttpServletResponse();
        MockFilterChain filterChain = new MockFilterChain();

        filter.doFilterInternal(request, response, filterChain);

        assertNotNull(filterChain.getRequest(), "La cadena de filtros debió haber continuado");
        assertEquals(HttpStatus.OK.value(), response.getStatus());
    }

    @Test
    void doFilterInternal_ShouldReturnForbidden_WhenHeaderMissingOrInvalid() throws ServletException, IOException {
        MockHttpServletRequest request = new MockHttpServletRequest();
        request.addHeader("X-Source", "mobile_app_direct_hack");
        MockHttpServletResponse response = new MockHttpServletResponse();
        MockFilterChain filterChain = new MockFilterChain();

        filter.doFilterInternal(request, response, filterChain);

        assertNull(filterChain.getRequest(), "La cadena de filtros NO debió continuar");
        assertEquals(HttpStatus.FORBIDDEN.value(), response.getStatus());
        assertTrue(response.getContentAsString().contains("Forbidden: Direct access to this microservice is not allowed"));
    }
}
