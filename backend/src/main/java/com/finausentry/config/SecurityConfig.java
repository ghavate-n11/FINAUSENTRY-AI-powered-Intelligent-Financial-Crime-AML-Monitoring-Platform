package com.finausentry.config;

import com.finausentry.security.JwtAuthenticationEntryPoint;
import com.finausentry.security.JwtAuthenticationFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.config.annotation.authentication.configuration.AuthenticationConfiguration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.annotation.web.configurers.AbstractHttpConfigurer;
import org.springframework.security.config.annotation.web.configurers.HeadersConfigurer;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;

/**
 * ============================================================================
 * FINAUSENTRY AML PLATFORM - SPRING SECURITY CONFIGURATION
 * ============================================================================
 * Establishes a stateless, token-driven security boundary:
 * 1. Disables CSRF (not needed for stateless JWT architectures).
 * 2. Enforces CORS policy tailored for the React dashboard.
 * 3. Mounts the JwtAuthenticationFilter before Spring's UsernamePasswordAuthenticationFilter.
 * 4. Protects compliance, alert, and case endpoints via Role-Based Access Control (RBAC).
 * 5. Enables H2 local developer console when running in local dev mode.
 * ============================================================================
 */
@Configuration
@EnableWebSecurity
@EnableMethodSecurity
public class SecurityConfig {

    private final CorsConfig corsConfig;
    private final JwtAuthenticationFilter jwtAuthenticationFilter;
    private final JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint;

    public SecurityConfig(CorsConfig corsConfig,
                          JwtAuthenticationFilter jwtAuthenticationFilter,
                          JwtAuthenticationEntryPoint jwtAuthenticationEntryPoint) {
        this.corsConfig = corsConfig;
        this.jwtAuthenticationFilter = jwtAuthenticationFilter;
        this.jwtAuthenticationEntryPoint = jwtAuthenticationEntryPoint;
    }

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder();
    }

    @Bean
    public AuthenticationManager authenticationManager(AuthenticationConfiguration config) throws Exception {
        return config.getAuthenticationManager();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
                .csrf(AbstractHttpConfigurer::disable)
                .cors(cors -> cors.configurationSource(corsConfig.corsConfigurationSource()))
                .exceptionHandling(ex -> ex.authenticationEntryPoint(jwtAuthenticationEntryPoint))
                .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
                .authorizeHttpRequests(auth -> auth
                        // Public system health and info endpoints
                        .requestMatchers("/api/v1/health/**", "/api/v1/system/**").permitAll()
                        // Public authentication endpoints (login, register)
                        .requestMatchers("/api/v1/auth/**").permitAll()
                        // AI Assistant endpoints (accessible for AML inquiry)
                        .requestMatchers("/api/v1/ai/**").permitAll()
                        // Public transaction read endpoints for demo convenience
                        .requestMatchers("/api/v1/transactions/**").permitAll()
                        .requestMatchers("/api/v1/dashboard/**").permitAll()
                        // Allow local H2 Console
                        .requestMatchers("/h2-console/**").permitAll()
                        // Protected AML workflows & administration
                        .requestMatchers("/api/v1/customers/**", "/api/v1/accounts/**", "/api/v1/risk-assessments/**").authenticated()
                        .requestMatchers("/api/v1/reports/**").authenticated()
                        .requestMatchers("/api/v1/rules/**").authenticated()
                        .requestMatchers("/api/v1/alerts/**").authenticated()
                        .requestMatchers("/api/v1/cases/**").authenticated()
                        .requestMatchers("/api/v1/users/**").hasRole("ADMIN")
                        .requestMatchers("/api/v1/audit/**").hasAnyRole("ADMIN", "COMPLIANCE_OFFICER")
                        // Default catch-all
                        .anyRequest().authenticated()
                )
                // Disable frameOptions to allow H2 Console in browser iframe
                .headers(headers -> headers.frameOptions(HeadersConfigurer.FrameOptionsConfig::disable))
                // Attach our JWT authentication filter
                .addFilterBefore(jwtAuthenticationFilter, UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }
}
