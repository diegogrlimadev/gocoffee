package com.gocoffe.api.security;

import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicLong;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class LoginAttemptServiceTest {

    private static final String EMAIL = "ana@cafe.com";
    private static final String ADDRESS = "192.0.2.1";
    private static final String OTHER_ADDRESS = "192.0.2.2";

    // Relógio simulado, em nanossegundos.
    private final AtomicLong now = new AtomicLong();
    private final LoginAttemptService service = new LoginAttemptService(now::get);

    @Test
    void shouldBlockOnFifthFailure() {
        fail(EMAIL, 4);
        assertFalse(service.isBlocked(EMAIL, ADDRESS));

        fail(EMAIL, 1);
        assertTrue(service.isBlocked(EMAIL, ADDRESS));
    }

    @Test
    void shouldBlockOnlySameEmailAndAddress() {
        fail(EMAIL, 5);

        assertFalse(service.isBlocked(EMAIL, OTHER_ADDRESS));
        assertFalse(service.isBlocked("bia@cafe.com", ADDRESS));
    }

    @Test
    void shouldCountSameEmailWrittenInDifferentWays() {
        fail(EMAIL, 4);
        fail("  ANA@Cafe.com ", 1);

        assertTrue(service.isBlocked(EMAIL, ADDRESS));
    }

    @Test
    void shouldCutHugeEmails() {
        String longestEmail = "a".repeat(254);

        fail(longestEmail + "b".repeat(100_000), 5);

        assertTrue(service.isBlocked(longestEmail, ADDRESS));
    }

    @Test
    void shouldUnblockAfterFifteenMinutes() {
        fail(EMAIL, 5);

        advance(Duration.ofMinutes(14));
        assertTrue(service.isBlocked(EMAIL, ADDRESS));

        advance(Duration.ofMinutes(1));
        assertFalse(service.isBlocked(EMAIL, ADDRESS));
    }

    @Test
    void shouldResetEmailCountAfterSuccess() {
        fail(EMAIL, 4);
        service.recordSuccess(EMAIL, ADDRESS);
        fail(EMAIL, 4);

        assertFalse(service.isBlocked(EMAIL, ADDRESS));
    }

    @Test
    void shouldBlockAddressThatTriesManyEmails() {
        for (int i = 0; i < 50; i++) {
            fail("pessoa" + i + "@cafe.com", 1);
        }
        service.recordSuccess("pessoa0@cafe.com", ADDRESS);

        assertTrue(service.isBlocked(EMAIL, ADDRESS));
        assertFalse(service.isBlocked(EMAIL, OTHER_ADDRESS));
    }

    @Test
    void shouldNotLoseSimultaneousFailures() {
        // Repete porque o erro de concorrência só aparece às vezes.
        for (int round = 0; round < 200; round++) {
            String email = "pessoa" + round + "@cafe.com";
            String address = "endereco-" + round;
            CountDownLatch start = new CountDownLatch(1);

            try (ExecutorService executor = Executors.newFixedThreadPool(5)) {
                for (int i = 0; i < 5; i++) {
                    executor.submit(() -> {
                        start.await();
                        service.recordFailure(email, address);
                        return null;
                    });
                }
                start.countDown();
            }

            assertTrue(service.isBlocked(email, address), "Erro perdido na rodada " + round);
        }
    }

    private void fail(String email, int times) {
        for (int i = 0; i < times; i++) {
            service.recordFailure(email, ADDRESS);
        }
    }

    private void advance(Duration duration) {
        now.addAndGet(duration.toNanos());
    }
}
