package com.digitaladdress.domain.auth.filter;

import com.digitaladdress.common.ratelimit.RateLimitService;
import com.digitaladdress.domain.auth.service.ApiKeyService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Slf4j
@RequiredArgsConstructor
public class ApiKeyAuthFilter extends OncePerRequestFilter {

    private static final String API_KEY_HEADER = "X-API-Key";

    /**
     * Paths that are admin-only (JWT) or infrastructure — skip API key processing entirely.
     * Tenant routes (/api/v1/addresses/**) are intentionally NOT listed here so they always
     * go through API key validation, even when an admin JWT is also present in the request.
     */
    private static final String[] SKIP_PATHS = {
        "/api/v1/admin/",
        "/swagger-ui",
        "/api-docs",
        "/actuator"
    };

    private final ApiKeyService    apiKeyService;
    private final RateLimitService rateLimitService;

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = request.getRequestURI();
        for (String skip : SKIP_PATHS) {
            if (path.startsWith(skip)) {
                return true;
            }
        }
        return false;
        // NOTE: We do NOT skip based on existing authentication here.
        // An admin JWT will be present on tenant-view requests (browser sends it on all calls),
        // but for tenant routes we must still process X-API-Key and set the tenant principal.
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        String apiKey = request.getHeader(API_KEY_HEADER);

        if (apiKey == null || apiKey.isBlank()) {
            filterChain.doFilter(request, response);
            return;
        }

        Optional<UUID> tenantId;
        try {
            tenantId = apiKeyService.validateApiKey(apiKey);
        } catch (Exception e) {
            log.error("Unexpected error validating API key: {}", e.getMessage(), e);
            response.setStatus(HttpServletResponse.SC_INTERNAL_SERVER_ERROR);
            response.setContentType("application/json");
            response.getWriter().write(
                "{\"success\":false,\"error\":{\"code\":\"INTERNAL_ERROR\"," +
                "\"message\":\"Authentication service temporarily unavailable\"}}");
            return;
        }

        if (tenantId.isEmpty()) {
            response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
            response.setContentType("application/json");
            response.getWriter().write(
                "{\"success\":false,\"error\":{\"code\":\"INVALID_API_KEY\"," +
                "\"message\":\"Invalid or expired API key\"}}");
            return;
        }

        // Rate limit check
        RateLimitService.RateLimitResult rl = rateLimitService.checkRateLimit(
            tenantId.get(), request.getRequestURI());

        response.setHeader("X-RateLimit-Remaining-Minute", String.valueOf(rl.getRemainingMinute()));
        response.setHeader("X-RateLimit-Remaining-Day",    String.valueOf(rl.getRemainingDay()));

        if (!rl.isAllowed()) {
            response.setStatus(429);
            response.setContentType("application/json");
            response.getWriter().write(
                "{\"success\":false,\"error\":{\"code\":\"RATE_LIMIT_EXCEEDED\"," +
                "\"message\":\"" + rl.getMessage() + "\"," +
                "\"retryAfterSeconds\":" + rl.getRetryAfterSeconds() + "}}");
            return;
        }

        // Overwrite any existing principal (e.g. admin JWT) with the tenant UUID.
        // This is intentional: on tenant routes the API key identity always wins.
        UsernamePasswordAuthenticationToken auth = new UsernamePasswordAuthenticationToken(
            tenantId.get(),
            null,
            List.of(new SimpleGrantedAuthority("ROLE_TENANT"))
        );
        SecurityContextHolder.getContext().setAuthentication(auth);

        filterChain.doFilter(request, response);
    }
}
