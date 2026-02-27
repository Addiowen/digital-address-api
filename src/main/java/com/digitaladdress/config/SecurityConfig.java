package com.digitaladdress.config;

import com.digitaladdress.common.ratelimit.RateLimitService;
import com.digitaladdress.domain.auth.filter.ApiKeyAuthFilter;
import com.digitaladdress.domain.auth.filter.JwtAuthFilter;
import com.digitaladdress.domain.auth.service.ApiKeyService;
import com.digitaladdress.domain.auth.service.JwtService;
import lombok.RequiredArgsConstructor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;

import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.cors.CorsConfiguration;
import org.springframework.web.cors.CorsConfigurationSource;
import org.springframework.web.cors.UrlBasedCorsConfigurationSource;

import java.util.List;

@Configuration
@EnableWebSecurity
@EnableMethodSecurity
@RequiredArgsConstructor
public class SecurityConfig {

    private final ApiKeyService    apiKeyService;
    private final RateLimitService rateLimitService;
    private final JwtService       jwtService;

    private static final String[] PUBLIC_PATHS = {
        "/swagger-ui/**",
        "/api-docs/**",
        "/actuator/health",
        "/actuator/health/**",
        "/api/v1/admin/auth/login",
        "/api/v1/admin/auth/change-password"
    };

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .csrf(csrf -> csrf.disable())
            .cors(cors -> cors.configurationSource(corsConfigurationSource()))
            .sessionManagement(sm -> sm.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .authorizeHttpRequests(auth -> auth
                .requestMatchers(PUBLIC_PATHS).permitAll()
                .requestMatchers("/api/v1/admin/**").hasRole("ADMIN")
                .anyRequest().authenticated()
            )
            // JWT filter runs first → sets ROLE_ADMIN for admin routes
            // ApiKeyFilter runs after → sets ROLE_TENANT for tenant routes (skips if already authed)
            .addFilterBefore(jwtAuthFilter(),   UsernamePasswordAuthenticationFilter.class)
            .addFilterAfter(apiKeyAuthFilter(), JwtAuthFilter.class);

        return http.build();
    }

    @Bean
    public JwtAuthFilter jwtAuthFilter() {
        return new JwtAuthFilter(jwtService);
    }

    @Bean
    public ApiKeyAuthFilter apiKeyAuthFilter() {
        return new ApiKeyAuthFilter(apiKeyService, rateLimitService);
    }

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration config = new CorsConfiguration();
        config.setAllowedOriginPatterns(List.of("*"));
        config.setAllowedMethods(List.of("GET", "POST", "PUT", "DELETE", "PATCH", "OPTIONS"));
        config.setAllowedHeaders(List.of("*"));
        config.setAllowCredentials(true);

        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", config);
        return source;
    }
}
