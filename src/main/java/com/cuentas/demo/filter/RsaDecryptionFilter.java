package com.cuentas.demo.filter;

import com.cuentas.demo.util.JWEUtil;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.stream.Collectors;

@Component
public class RsaDecryptionFilter extends OncePerRequestFilter {

    private static final Logger log = LoggerFactory.getLogger(RsaDecryptionFilter.class);
    private final JWEUtil jweUtil;
    private static final ObjectMapper objectMapper = new ObjectMapper();
    private static final String ENCRYPTED_FIELD = "encrypted";

    public RsaDecryptionFilter(JWEUtil jweUtil) {
        this.jweUtil = jweUtil;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        if (("POST".equalsIgnoreCase(request.getMethod()) || "PUT".equalsIgnoreCase(request.getMethod())) &&
                request.getRequestURI().contains("/api/")) {

            try {
                String originalBody = request.getReader().lines().collect(Collectors.joining(System.lineSeparator()));
                
                if (originalBody != null && !originalBody.trim().isEmpty()) {
                    JsonNode jsonNode = objectMapper.readTree(originalBody);
                    
                    if (jsonNode.has(ENCRYPTED_FIELD) && !jsonNode.get(ENCRYPTED_FIELD).isNull()) {
                        String jweToken = jsonNode.get(ENCRYPTED_FIELD).asText();
                        String decryptedBody = jweUtil.decrypt(jweToken);
                        log.info("[Pago E2E] Payload descifrado: {}", decryptedBody);
                        
                        CachedBodyHttpServletRequest wrapper = new CachedBodyHttpServletRequest(request, decryptedBody);
                        filterChain.doFilter(wrapper, response);
                        return;
                    } else {
                        // El body no tiene el campo "encrypted", tal vez ya venía plano
                        CachedBodyHttpServletRequest wrapper = new CachedBodyHttpServletRequest(request, originalBody);
                        filterChain.doFilter(wrapper, response);
                        return;
                    }
                }
            } catch (Exception e) {
                log.error("Error descifrando la petición en RsaDecryptionFilter", e);
                // Si falla el descifrado, podemos arrojar excepción o continuar. Generalmente queremos abortar si falló la seguridad.
                response.sendError(HttpServletResponse.SC_BAD_REQUEST, "Invalid Encrypted Payload: " + e.getMessage());
                return;
            }
        }

        filterChain.doFilter(request, response);
    }
}
