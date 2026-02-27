package com.digitaladdress.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * Isolated config so PasswordEncoder is available early in the context lifecycle,
 * breaking the circular dependency:
 *   SecurityConfig → AdminAuthService → PasswordEncoder → SecurityConfig
 *
 * Also declares a no-op UserDetailsService to prevent Spring Boot's
 * UserDetailsServiceAutoConfiguration from generating a random password on startup.
 * This app uses stateless JWT + API key auth — Spring's built-in user system is not used.
 */
@Configuration
public class PasswordEncoderConfig {

    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(12);
    }

    @Bean
    public UserDetailsService userDetailsService() {
        // Returning an empty implementation prevents Spring Boot from activating
        // UserDetailsServiceAutoConfiguration and printing the "generated security password" warning.
        // All authentication is handled by JwtAuthFilter and ApiKeyAuthFilter.
        return username -> {
            throw new org.springframework.security.core.userdetails.UsernameNotFoundException(
                "This application does not use Spring's UserDetailsService. " +
                "Authentication is handled via JWT and API key filters.");
        };
    }
}
