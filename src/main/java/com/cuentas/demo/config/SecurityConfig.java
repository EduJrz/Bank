package com.cuentas.demo.config;

import com.cuentas.demo.util.ConfigConstants;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    private final GatewaySecurityFilter gatewaySecurityFilter;

    public SecurityConfig(GatewaySecurityFilter gatewaySecurityFilter) {
        this.gatewaySecurityFilter = gatewaySecurityFilter;
    }

    @Bean
    @SuppressWarnings("java:S4502") // CSRF disabled intentionally: stateless REST API using token-based auth
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(AbstractHttpConfigurer::disable)
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(ConfigConstants.PUBLIC_MATCHERS).permitAll()
                .anyRequest().authenticated()
            )
            .oauth2ResourceServer(oauth2 -> oauth2
                .jwt(Customizer.withDefaults())
            )
            .addFilterBefore(gatewaySecurityFilter, UsernamePasswordAuthenticationFilter.class);
        return http.build();
    }
}
