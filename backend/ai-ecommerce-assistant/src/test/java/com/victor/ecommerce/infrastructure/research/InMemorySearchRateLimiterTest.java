package com.victor.ecommerce.infrastructure.research;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InMemorySearchRateLimiterTest {

    @Test
    void permitsOneRequestPerInterval() {
        var clock = new MutableClock(Instant.parse("2026-12-02T00:00:00Z"));
        var limiter = new InMemorySearchRateLimiter(clock);

        assertTrue(limiter.tryAcquire());
        assertFalse(limiter.tryAcquire());
        clock.advanceSeconds(1);
        assertTrue(limiter.tryAcquire());
    }

    private static final class MutableClock extends Clock {
        private Instant instant;

        private MutableClock(Instant instant) {
            this.instant = instant;
        }

        private void advanceSeconds(long seconds) {
            instant = instant.plusSeconds(seconds);
        }

        @Override
        public ZoneOffset getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(java.time.ZoneId zone) {
            return this;
        }

        @Override
        public Instant instant() {
            return instant;
        }
    }
}
