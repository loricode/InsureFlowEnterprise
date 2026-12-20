package com.insureflow.shared.security;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Cerrado por defecto: una ruta nueva nace protegida, aunque a su autor se le olvide. Solo se abre lo que está en la lista.
 * El inicio de sesión llega en el módulo 03; hasta entonces, nadie puede entrar al resto.
 */
@Configuration
class SecurityConfig {

    private static final String[] PUBLIC = {"/api/system/info", "/actuator/health", "/actuator/health/**"};

    @Bean
    SecurityFilterChain apiSecurity(HttpSecurity http, LoginRequired loginRequired) {
        return http
                .authorizeHttpRequests(auth -> auth
                        .requestMatchers(PUBLIC).permitAll()
                        .anyRequest().denyAll())
                // Sin cookies de sesión no hay nada que un sitio ajeno pueda aprovechar (CSRF)
                .csrf(csrf -> csrf.disable())
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .exceptionHandling(errors -> errors.authenticationEntryPoint(loginRequired))
                .build();
    }

    /** Sin este bean, Spring Boot crea un usuario «user» y escribe su contraseña en el registro. */
    @Bean
    UserDetailsService noUsersYet() {
        return username -> {
            throw new UsernameNotFoundException("El inicio de sesión todavía no existe");
        };
    }
}
