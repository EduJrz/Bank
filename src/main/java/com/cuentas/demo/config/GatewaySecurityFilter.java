package com.cuentas.demo.config;

import com.cuentas.demo.util.ConfigConstants;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
public class GatewaySecurityFilter extends OncePerRequestFilter {

    @Value("${gateway.security.required-header:X-Source}")
    private String requiredHeader;

    @Value("${gateway.security.required-value:gateway}")
    private String requiredValue;

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String gatewayHeader = request.getHeader(requiredHeader);

        if (requiredValue.equals(gatewayHeader)) {
            filterChain.doFilter(request, response);
        } else {
            response.setStatus(HttpStatus.FORBIDDEN.value());
            response.getWriter().write(ConfigConstants.MSG_GATEWAY_FORBIDDEN);
        }
    }
}
