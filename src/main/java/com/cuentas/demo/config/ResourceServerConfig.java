package com.cuentas.demo.config;

import com.cuentas.demo.util.ConfigConstants;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.web.SecurityFilterChain;

//@Configuration
//@EnableWebSecurity
public class ResourceServerConfig {

    //@Bean
    public SecurityFilterChain resourceServerFilterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(authorize -> authorize
                .requestMatchers(ConfigConstants.PUBLIC_MATCHERS).permitAll()
                // Toda otra petición (incluyendo /api/operations) requerirá token válido
                .anyRequest().authenticated()
            )
            .oauth2ResourceServer(oauth2 -> oauth2
                .jwt(Customizer.withDefaults())
            );

        // CSRF deshabilitado intencionalmente: API REST stateless con JWT en Authorization header.
        // CSRF solo aplica a autenticación basada en cookies de sesión, no a tokens JWT.
        http.csrf(csrf -> csrf.disable());

        return http.build();
    }
}
