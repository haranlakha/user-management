package org.example.security;

import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

// Limits failed logins. Counts are kept in memory, so they reset when the app restarts.
@Service
public class LoginAttemptService {

    static final int MAX_ATTEMPTS_PER_ACCOUNT = 5;
    static final int MAX_ATTEMPTS_PER_IP = 20;
    static final Duration WINDOW = Duration.ofMinutes(15);

    private final Map<String, Attempts> attempts = new HashMap<>();
    private final Clock clock;

    public LoginAttemptService() {
        this(Clock.systemUTC());
    }

    LoginAttemptService(Clock clock) {
        this.clock = clock;
    }

    // Counts an attempt before the password is checked, so parallel requests can't get past the limit.
    // Returns how long to wait, or Duration.ZERO if the login may go ahead.
    public synchronized Duration startAttempt(String identifier, String ip) {
        Instant now = clock.instant();
        attempts.values().removeIf(a -> !now.isBefore(a.expiresAt));

        Attempts account = attempts.get(accountKey(identifier, ip));
        Attempts address = attempts.get(ipKey(ip));

        if (account != null && account.count >= MAX_ATTEMPTS_PER_ACCOUNT) {
            return Duration.between(now, account.expiresAt);
        }
        if (address != null && address.count >= MAX_ATTEMPTS_PER_IP) {
            return Duration.between(now, address.expiresAt);
        }

        attempts.computeIfAbsent(accountKey(identifier, ip), k -> new Attempts(now.plus(WINDOW))).count++;
        attempts.computeIfAbsent(ipKey(ip), k -> new Attempts(now.plus(WINDOW))).count++;
        return Duration.ZERO;
    }

    // A successful login clears the account's count and doesn't count against the IP address
    public synchronized void loginSucceeded(String identifier, String ip) {
        attempts.remove(accountKey(identifier, ip));
        Attempts address = attempts.get(ipKey(ip));
        if (address != null && address.count > 0) {
            address.count--;
        }
    }

    private static String accountKey(String identifier, String ip) {
        return "account:" + ip + ":" + identifier.toLowerCase(Locale.ROOT);
    }

    private static String ipKey(String ip) {
        return "ip:" + ip;
    }

    private static class Attempts {
        private final Instant expiresAt;
        private int count;

        private Attempts(Instant expiresAt) {
            this.expiresAt = expiresAt;
        }
    }
}
