package com.example.apigateway.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.Customizer;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;

/**
 * Restriction de l'accès aux routes de la gateway (OAuth2 + JWT).
 * <p>
 * Le code du cours utilisait la syntaxe {@code .and()}, supprimée dans
 * Spring Security 7 : on utilise ici la syntaxe "lambda" équivalente.
 */
@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

    @Bean
    public SecurityWebFilterChain securityFilterChain(ServerHttpSecurity http) {
        http
                // API sans état authentifiée par jeton : pas besoin de protection CSRF
                .csrf(ServerHttpSecurity.CsrfSpec::disable)
                .authorizeExchange(exchanges -> exchanges
                        // Routes protégées : route déclarée + route créée par le discovery locator
                        .pathMatchers("/products/**", "/product-service/**").authenticated()
                        .anyExchange().permitAll())
                .oauth2ResourceServer(oauth2 -> oauth2.jwt(Customizer.withDefaults()));
        return http.build();
    }
}
