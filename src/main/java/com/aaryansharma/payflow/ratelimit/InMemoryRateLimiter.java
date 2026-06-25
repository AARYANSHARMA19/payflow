package com.aaryansharma.payflow.ratelimit;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Default fixed-window rate limiter kept in memory. Suitable for a single
 * instance / local development; the Redis implementation is used in production.
 */
@Component
@Profile("!prod")
public class InMemoryRateLimiter implements RateLimiter {

    private record Window(Instant start, int count) {
    }

    private static final Duration WINDOW = Duration.ofMinutes(1);

    private final Map<String, Window> windows = new ConcurrentHashMap<>();
    private final int limit;

    public InMemoryRateLimiter(@Value("${app.ratelimit.requests-per-minute:60}") int limit) {
        this.limit = limit;
    }

    @Override
    public boolean tryAcquire(String key) {
        Instant now = Instant.now();
        Window updated = windows.compute(key, (k, current) -> {
            if (current == null || now.isAfter(current.start().plus(WINDOW))) {
                return new Window(now, 1);
            }
            return new Window(current.start(), current.count() + 1);
        });
        return updated.count() <= limit;
    }
}
