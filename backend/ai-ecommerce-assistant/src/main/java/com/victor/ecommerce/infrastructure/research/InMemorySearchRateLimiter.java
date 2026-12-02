package com.victor.ecommerce.infrastructure.research;

import com.victor.ecommerce.application.research.SearchRateLimiter;
import jakarta.enterprise.context.ApplicationScoped;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;

@ApplicationScoped
public class InMemorySearchRateLimiter implements SearchRateLimiter {

    private static final Duration MINIMUM_INTERVAL = Duration.ofSeconds(1);

    private final Clock clock;
    private Instant lastRequest;

    public InMemorySearchRateLimiter() {
        this(Clock.systemUTC());
    }

    InMemorySearchRateLimiter(Clock clock) {
        this.clock = clock;
    }

    @Override
    public synchronized boolean tryAcquire() {
        Instant now = clock.instant();
        if (lastRequest != null && now.isBefore(lastRequest.plus(MINIMUM_INTERVAL))) {
            return false;
        }
        lastRequest = now;
        return true;
    }
}
