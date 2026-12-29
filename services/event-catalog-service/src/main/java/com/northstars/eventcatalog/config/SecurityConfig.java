package com.northstars.eventcatalog.config;

import com.northstars.eventcatalog.security.JwtAuthenticationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpMethod;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity // Controller tepesine @PreAuthorize yazabilmek için şart
public class SecurityConfig {

    private final JwtAuthenticationFilter jwtAuthenticationFilter;

    public SecurityConfig(JwtAuthenticationFilter jwtAuthenticationFilter) {
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(csrf -> csrf.disable()) // Stateless (JWT) olduğu için CSRF'i kapatıyoruz
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS)) // Session tutma
                .authorizeHttpRequests(auth -> auth
                        // 1. HERKESE AÇIK OLANLAR (Public)
                        // Etkinlikleri listeleme ve detay görme herkese açık olmalı
                        .requestMatchers(HttpMethod.GET, "/api/events/**").permitAll()
                        .requestMatchers("/api/events/search/**").permitAll()
                        .requestMatchers("/api/events/ping").permitAll() // Health check

                        // Swagger / OpenAPI Dokümantasyon adresleri (Geliştirme için açık kalsın)
                        .requestMatchers("/v3/api-docs/**", "/swagger-ui/**", "/swagger-ui.html").permitAll()

                        // 2. KAPALI OLANLAR (Private)
                        // Yukarıdakiler dışındaki her şey (POST, PUT, DELETE vb.) kimlik (Token) ister.
                        .anyRequest().authenticated()
                )
                // Kendi filtremizi Spring Security zincirine ekliyoruz
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}