package com.jzargo.pricing.config.security;

import org.springframework.boot.autoconfigure.condition.ConditionalOnBooleanProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@ConditionalOnBooleanProperty("security.enabled")
public class SecurityConfig {
    @Bean
    public SecurityFilterChain springSecurityFilterChain(HttpSecurity http) {
        return http
                .csrf(AbstractHttpConfigurer::disable)
                .authorizeHttpRequests(
                        authorizer ->
                                authorizer.requestMatchers(HttpMethod.POST, "/api/promotion")
                                        .hasAnyAuthority(
                                                "SCOPE_ROLE_SHOP_OWNER",
                                                "ROLE_SHOP_OWNER",
                                                "SCOPE_ROLE_WORKER",
                                                "ROLE_WORKER")
                )
                .sessionManagement(
                        sessionManager ->
                                sessionManager.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
                )
                .oauth2ResourceServer(jwt ->
                        jwt.jwt(Customizer.withDefaults())
                )
                .build();
    }
}
