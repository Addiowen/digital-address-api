package com.digitaladdress.domain.auth.service;

import com.digitaladdress.domain.auth.entity.ApiCredential;
import com.digitaladdress.domain.auth.repository.ApiCredentialRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.Duration;
import java.util.Base64;
import java.util.Optional;
import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class ApiKeyService {

    private static final String LIVE_PREFIX    = "dak_live_";
    private static final String SANDBOX_PREFIX = "dak_test_";
    private static final int    KEY_BYTES      = 32;
    private static final String CACHE_PREFIX   = "api_key:";

    private final ApiCredentialRepository     credentialRepository;
    private final PasswordEncoder             passwordEncoder;
    private final RedisTemplate<String, String> redisTemplate;
    private final SecureRandom                secureRandom = new SecureRandom();

    /**
     * Create a new API key pair for a tenant.
     * The raw key is returned ONCE and never stored in plain text.
     */
    @Transactional
    public ApiKeyCreationResult createApiKey(UUID tenantId, String environment) {
        byte[] keyBytes = new byte[KEY_BYTES];
        secureRandom.nextBytes(keyBytes);

        String prefix = "LIVE".equalsIgnoreCase(environment) ? LIVE_PREFIX : SANDBOX_PREFIX;
        String rawKey = prefix + Base64.getUrlEncoder().withoutPadding().encodeToString(keyBytes);
        String keyPrefix = rawKey.substring(0, Math.min(12, rawKey.length()));

        ApiCredential credential = ApiCredential.builder()
            .tenantId(tenantId)
            .apiKey(rawKey)
            .apiKeyPrefix(keyPrefix)
            .apiSecretHash(passwordEncoder.encode(rawKey))
            .environment(environment.toUpperCase())
            .build();

        credentialRepository.save(credential);

        // Cache in Redis for fast auth — TTL 24h, refreshed on each use
        redisTemplate.opsForValue().set(
            CACHE_PREFIX + rawKey,
            tenantId.toString(),
            Duration.ofHours(24));

        log.info("API key created for tenant: {}, env: {}", tenantId, environment);

        return ApiKeyCreationResult.builder()
            .apiKey(rawKey)
            .keyPrefix(keyPrefix)
            .environment(environment.toUpperCase())
            .message("Store this API key securely — it will not be shown again.")
            .build();
    }

    /**
     * Validate an API key: Redis first (sub-millisecond), DB fallback.
     */
    public Optional<UUID> validateApiKey(String rawKey) {
        if (rawKey == null || rawKey.isBlank()) return Optional.empty();

        String cacheKey = CACHE_PREFIX + rawKey;
        String cached   = redisTemplate.opsForValue().get(cacheKey);

        if (cached != null) {
            redisTemplate.expire(cacheKey, Duration.ofHours(24)); // refresh TTL
            return Optional.of(UUID.fromString(cached));
        }

        return credentialRepository.findByApiKeyAndActiveTrue(rawKey)
            .map(cred -> {
                redisTemplate.opsForValue().set(
                    cacheKey, cred.getTenantId().toString(), Duration.ofHours(24));
                return cred.getTenantId();
            });
    }

    @Transactional
    public void revokeApiKey(String apiKey, UUID tenantId) {
        credentialRepository.findByApiKeyAndActiveTrue(apiKey).ifPresent(cred -> {
            if (!cred.getTenantId().equals(tenantId)) {
                throw new SecurityException("Cannot revoke API key belonging to another tenant");
            }
            cred.setActive(false);
            credentialRepository.save(cred);
            redisTemplate.delete(CACHE_PREFIX + apiKey);
            log.info("API key revoked for tenant: {}", tenantId);
        });
    }

    @lombok.Builder
    @lombok.Data
    public static class ApiKeyCreationResult {
        private String apiKey;
        private String keyPrefix;
        private String environment;
        private String message;
    }
}
