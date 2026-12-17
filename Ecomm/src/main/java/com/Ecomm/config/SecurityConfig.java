package com.Ecomm.config;

import com.Ecomm.security.JwtAuthenticationFilter;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Map;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    @Bean
    public SecurityFilterChain securityFilterChain(
            HttpSecurity http, ObjectMapper mapper) throws Exception {

        http
            .csrf(csrf -> csrf.disable())

            .sessionManagement(sm ->
                sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS)
            )

            .authorizeHttpRequests(auth ->
                 auth

                      // ---- Public endpoints ----
                      .requestMatchers("/api/auth/**").permitAll()
                      .requestMatchers("/api/payments/webhook").permitAll()

                      // ---- Public product viewing ----
                      .requestMatchers(HttpMethod.GET, "/api/products/**").permitAll()

                      // ---- Admin: product management ----
                      .requestMatchers(HttpMethod.POST, "/api/products/**").hasRole("ADMIN")
                      .requestMatchers(HttpMethod.PUT, "/api/products/**").hasRole("ADMIN")
                      .requestMatchers(HttpMethod.PATCH, "/api/products/**").hasRole("ADMIN")
                      .requestMatchers(HttpMethod.DELETE, "/api/products/**").hasRole("ADMIN")

                      // ---- User: User Profile ----
                      .requestMatchers(HttpMethod.GET, "/api/users/me").authenticated()

                      // ---- Admin: users and orders ----
                      .requestMatchers(HttpMethod.GET, "/api/users").hasRole("ADMIN")
                      .requestMatchers(HttpMethod.GET, "/api/orders").hasRole("ADMIN")
                      .requestMatchers(HttpMethod.PUT, "/api/orders/*/status").hasRole("ADMIN")

                      // ---- Customer features (NEW: cart) ----
                      .requestMatchers("/api/cart/**").hasAnyRole("USER", "ADMIN")
                      .requestMatchers("/api/orders/**").hasAnyRole("USER", "ADMIN")
                      .requestMatchers("/api/payments/**").hasAnyRole("USER", "ADMIN")

                      // ---- Everything else needs a valid token ----
                      .anyRequest().authenticated()
            )

            .exceptionHandling(ex -> ex

                 .authenticationEntryPoint((
                      request,
                      response,
                      authException) -> {

                             String message = "Unauthorized Access!";
                             String error = (String) request.getAttribute("error");

                             if(error != null) {
                                message = error;
                             }

                             writeError(mapper, response, 401,
                                    "Unauthorized", message, request);
                      }
                 )

                 .accessDeniedHandler((request, response, denied) ->
                      writeError(mapper, response, 403,
                           "Forbidden", "Access denied!", request)
                 )
            )

            .addFilterBefore(
                jwtAuthenticationFilter,
                UsernamePasswordAuthenticationFilter.class
            );

        return http.build();
    }

    private void writeError(
        ObjectMapper mapper,
        HttpServletResponse response,
        int status,
        String error,
        String message,
        HttpServletRequest request) throws IOException {

        response.setStatus(status);
        response.setContentType("application/json");

        mapper.writeValue(response.getOutputStream(), Map.of(
            "timestamp", LocalDateTime.now().toString(),
            "status", status,
            "error", error,
            "message", message,
            "path", request.getRequestURI()
        ));
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(
         AuthenticationConfiguration configuration) throws Exception {

        return configuration
            .getAuthenticationManager();
    }
}