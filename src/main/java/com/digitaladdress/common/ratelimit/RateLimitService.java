package com.digitaladdress.common.ratelimit;

import lombok.Builder;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@Slf4j
@RequiredArgsConstructor
public class RateLimitService {

    private final RedisTemplate<String, String> redisTemplate;

    @Value("${app.rate-limit.starter.per-minute:60}")
    private int starterPerMinute;
    @Value("${app.rate-limit.starter.per-day:5000}")
    private int starterPerDay;

    @Value("${app.rate-limit.growth.per-minute:300}")
    private int growthPerMinute;
    @Value("${app.rate-limit.growth.per-day:200000}")
    private int growthPerDay;

    @Value("${app.rate-limit.enterprise.per-minute:2000}")
    private int enterprisePerMinute;
    @Value("${app.rate-limit.enterprise.per-day:5000000}")
    private int enterprisePerDay;

    /**
     * Sliding window rate limiter using Redis sorted sets.
     * Window = sorted set of request timestamps, cleaned on each check.
     */
    public RateLimitResult checkRateLimit(UUID tenantId, String endpoint) {
        // Default to STARTER limits; in production, look up tenant tier from cache
        return checkRateLimit(tenantId, endpoint, starterPerMinute, starterPerDay);
    }

    public RateLimitResult checkRateLimit(UUID tenantId, String endpoint,
                                           int limitPerMinute, int limitPerDay) {
        long nowMs  = System.currentTimeMillis();
        long oneMin = 60_000L;
        long oneDay = 86_400_000L;

        String minuteKey = "rl:min:" + tenantId;
        String dayKey    = "rl:day:" + tenantId;

        try {
            // Clean old entries
            redisTemplate.opsForZSet().removeRangeByScore(minuteKey, 0, nowMs - oneMin);
            redisTemplate.opsForZSet().removeRangeByScore(dayKey,    0, nowMs - oneDay);

            Long minuteCount = redisTemplate.opsForZSet().zCard(minuteKey);
            Long dayCount    = redisTemplate.opsForZSet().zCard(dayKey);

            long mc = minuteCount != null ? minuteCount : 0;
            long dc = dayCount    != null ? dayCount    : 0;

            if (mc >= limitPerMinute) {
                return RateLimitResult.exceeded(
                    "Rate limit exceeded: " + limitPerMinute + " req/min",
                    (int) ((nowMs - oneMin) / 1000 + 60),
                    0, (int) (limitPerDay - dc));
            }

            if (dc >= limitPerDay) {
                return RateLimitResult.exceeded(
                    "Daily quota exceeded: " + limitPerDay + " req/day",
                    (int) ((nowMs - oneDay) / 1000 + 86400),
                    (int) (limitPerMinute - mc), 0);
            }

            // Record this request
            String member = nowMs + ":" + Thread.currentThread().getId();
            redisTemplate.opsForZSet().add(minuteKey, member, nowMs);
            redisTemplate.opsForZSet().add(dayKey,    member, nowMs);
            redisTemplate.expire(minuteKey, java.time.Duration.ofSeconds(61));
            redisTemplate.expire(dayKey,    java.time.Duration.ofSeconds(86401));

            return RateLimitResult.allowed(
                (int) (limitPerMinute - mc - 1),
                (int) (limitPerDay    - dc - 1));

        } catch (Exception e) {
            log.warn("Rate limit check failed for tenant {}, allowing request: {}", tenantId, e.getMessage());
            return RateLimitResult.allowed(limitPerMinute, limitPerDay);
        }
    }

    @Data
    @Builder
    public static class RateLimitResult {
        private boolean allowed;
        private String  message;
        private int     remainingMinute;
        private int     remainingDay;
        private int     retryAfterSeconds;

        public static RateLimitResult allowed(int remainingMinute, int remainingDay) {
            return RateLimitResult.builder()
                .allowed(true)
                .remainingMinute(remainingMinute)
                .remainingDay(remainingDay)
                .build();
        }

        public static RateLimitResult exceeded(String message, int retryAfter,
                                                int remainingMinute, int remainingDay) {
            return RateLimitResult.builder()
                .allowed(false)
                .message(message)
                .retryAfterSeconds(retryAfter)
                .remainingMinute(remainingMinute)
                .remainingDay(remainingDay)
                .build();
        }
    }
}
