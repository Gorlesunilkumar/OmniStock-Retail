package com.omnistock.inventory.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {

        http
            .csrf(csrf -> csrf.disable())

            .sessionManagement(session ->
                session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )

            .authorizeHttpRequests(auth -> auth

                // Actuator
                .requestMatchers("/actuator/health").permitAll()

                // Swagger / OpenAPI
                .requestMatchers(
                    "/swagger-ui/**",
                    "/swagger-ui.html",
                    "/v3/api-docs/**"
                ).permitAll()

                // Internal service communication
                .requestMatchers(
                    HttpMethod.POST,
                    "/api/inventory/internal/**"
                ).hasRole("INTERNAL")

                // Inventory READ operations
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/inventory",
                    "/api/inventory/**"
                ).hasAnyRole("USER", "MANAGER")

                // Inventory CREATE operations
                .requestMatchers(
                    HttpMethod.POST,
                    "/api/inventory",
                    "/api/inventory/**"
                ).hasRole("MANAGER")

                // Inventory UPDATE operations
                .requestMatchers(
                    HttpMethod.PUT,
                    "/api/inventory",
                    "/api/inventory/**"
                ).hasRole("MANAGER")

                // Reconciliation READ
                .requestMatchers(
                    HttpMethod.GET,
                    "/api/reconciliation",
                    "/api/reconciliation/**"
                ).hasAnyRole("USER", "MANAGER")

                // Reconciliation CREATE
                .requestMatchers(
                    HttpMethod.POST,
                    "/api/reconciliation",
                    "/api/reconciliation/**"
                ).hasRole("MANAGER")

                // Everything else
                .anyRequest().authenticated()
            )

            .addFilterBefore(
                jwtAuthenticationFilter,
                UsernamePasswordAuthenticationFilter.class
            );

        return http.build();
    }
}