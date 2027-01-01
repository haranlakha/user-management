package org.example.security;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;

import static org.junit.jupiter.api.Assertions.*;

class LoginAttemptServiceTest {

    private static final String IP = "10.0.0.1";

    private final TestClock clock = new TestClock();
    private final LoginAttemptService service = new LoginAttemptService(clock);

    private boolean allowed(String identifier, String ip) {
        return service.startAttempt(identifier, ip).isZero();
    }

    private void failFiveTimes(String identifier) {
        for (int i = 0; i < LoginAttemptService.MAX_ATTEMPTS_PER_ACCOUNT; i++) {
            assertTrue(allowed(identifier, IP));
        }
    }

    @Test
    void blocksAccountAfterFiveFailures() {
        failFiveTimes("admin");

        assertEquals(LoginAttemptService.WINDOW, service.startAttempt("admin", IP));
    }

    @Test
    void changingCaseDoesNotAvoidTheLimit() {
        failFiveTimes("admin");

        assertFalse(allowed("ADMIN", IP));
    }

    @Test
    void otherAccountsAndAddressesAreNotBlocked() {
        failFiveTimes("admin");

        assertTrue(allowed("someone@example.com", IP));
        assertTrue(allowed("admin", "10.0.0.2"));
    }

    @Test
    void allowsLoginAgainAfterFifteenMinutes() {
        failFiveTimes("admin");

        clock.advance(LoginAttemptService.WINDOW.minusSeconds(1));
        assertFalse(allowed("admin", IP));
        clock.advance(Duration.ofSeconds(1));
        assertTrue(allowed("admin", IP));
    }

    @Test
    void successfulLoginResetsTheAccount() {
        for (int i = 0; i < 4; i++) {
            assertTrue(allowed("admin", IP));
        }
        service.loginSucceeded("admin", IP);

        failFiveTimes("admin");
    }

    @Test
    void blocksAddressThatTriesManyAccounts() {
        for (int i = 0; i < LoginAttemptService.MAX_ATTEMPTS_PER_IP; i++) {
            assertTrue(allowed("user" + i, IP));
        }

        assertFalse(allowed("another", IP));
        assertTrue(allowed("another", "10.0.0.2"));
    }

    @Test
    void successfulLoginsDoNotCountAgainstTheAddress() {
        for (int i = 0; i < 50; i++) {
            assertTrue(allowed("admin", IP));
            service.loginSucceeded("admin", IP);
        }
    }

    private static class TestClock extends Clock {
        private Instant now = Instant.parse("2027-01-01T00:00:00Z");

        void advance(Duration duration) {
            now = now.plus(duration);
        }

        @Override
        public Instant instant() {
            return now;
        }

        @Override
        public ZoneId getZone() {
            return ZoneOffset.UTC;
        }

        @Override
        public Clock withZone(ZoneId zone) {
            return this;
        }
    }
}
