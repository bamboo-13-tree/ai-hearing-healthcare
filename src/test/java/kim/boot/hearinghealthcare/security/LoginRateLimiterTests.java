package kim.boot.hearinghealthcare.security;

import static org.junit.jupiter.api.Assertions.*;
import java.time.*;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

class LoginRateLimiterTests {
    private static final class MutableClock extends Clock {
        private Instant time = Instant.parse("2026-12-23T00:00:00Z");
        @Override public ZoneId getZone() { return ZoneOffset.UTC; }
        @Override public Clock withZone(ZoneId zone) { return this; }
        @Override public Instant instant() { return time; }
    }

    @Test
    void limitsIdAcrossIpsAndExpiresAfterFifteenMinutes() {
        MutableClock clock = new MutableClock();
        LoginRateLimiter limiter = new LoginRateLimiter(clock);
        for (int i = 0; i < 5; i++) {
            limiter.check("same", "ip" + i);
            limiter.failure("same", "ip" + i);
        }
        assertLimited(() -> limiter.check("same", "other"));
        clock.time = clock.time.plusSeconds(899);
        assertLimited(() -> limiter.check("same", "other"));
        clock.time = clock.time.plusSeconds(1);
        assertDoesNotThrow(() -> limiter.check("same", "other"));
    }

    @Test
    void limitsIpAcrossDifferentIdsAndSuccessfulChecksDoNotCount() {
        LoginRateLimiter limiter = new LoginRateLimiter(new MutableClock());
        for (int i = 0; i < 30; i++) limiter.check("good", "ip");
        for (int i = 0; i < 20; i++) {
            limiter.check("id" + i, "ip");
            limiter.failure("id" + i, "ip");
        }
        assertLimited(() -> limiter.check("new", "ip"));
        assertDoesNotThrow(() -> limiter.check("new", "different"));
    }

    @Test
    void boundedKeysRejectNewKeysUntilOldFailuresExpire() {
        MutableClock clock = new MutableClock();
        LoginRateLimiter limiter = new LoginRateLimiter(clock);
        for (int i = 0; i < 5000; i++) {
            limiter.check("id" + i, "ip" + i);
            limiter.failure("id" + i, "ip" + i);
        }
        assertLimited(() -> limiter.check("overflow", "ip0"));
        assertLimited(() -> limiter.check("id0", "overflow"));
        assertDoesNotThrow(() -> limiter.check("id0", "ip0"));
        clock.time = clock.time.plusSeconds(900);
        assertDoesNotThrow(() -> limiter.check("overflow", "overflow"));
    }

    private static void assertLimited(Runnable operation) {
        var error = assertThrows(ResponseStatusException.class, operation::run);
        assertEquals(HttpStatus.TOO_MANY_REQUESTS, error.getStatusCode());
        assertEquals("TOO_MANY_REQUESTS", error.getReason());
    }
}
