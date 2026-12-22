package kim.boot.hearinghealthcare.security;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

final class LoginRateLimiter {
    private static final Duration WINDOW = Duration.ofMinutes(15);
    private static final int MAX_KEYS = 5000;
    private final Clock clock;
    private final Map<String, ArrayDeque<Instant>> ids = new HashMap<>();
    private final Map<String, ArrayDeque<Instant>> ips = new HashMap<>();

    LoginRateLimiter(Clock clock) {
        this.clock = clock;
    }

    // Calls are serialized by AuthSessionService, including the credential check.
    void check(String id, String ip) {
        Instant cutoff = clock.instant().minus(WINDOW);
        prune(ids, cutoff);
        prune(ips, cutoff);
        if (limited(ids, id, 5) || limited(ips, ip, 20)) {
            throw new ResponseStatusException(HttpStatus.TOO_MANY_REQUESTS, "TOO_MANY_REQUESTS");
        }
    }

    void failure(String id, String ip) {
        Instant now = clock.instant();
        ids.computeIfAbsent(id, ignored -> new ArrayDeque<>()).addLast(now);
        ips.computeIfAbsent(ip, ignored -> new ArrayDeque<>()).addLast(now);
    }

    private static boolean limited(Map<String, ArrayDeque<Instant>> failures, String key, int limit) {
        var existing = failures.get(key);
        return existing == null ? failures.size() >= MAX_KEYS : existing.size() >= limit;
    }

    private static void prune(Map<String, ArrayDeque<Instant>> failures, Instant cutoff) {
        failures.values().removeIf(times -> {
            while (!times.isEmpty() && !times.getFirst().isAfter(cutoff)) {
                times.removeFirst();
            }
            return times.isEmpty();
        });
    }
}
