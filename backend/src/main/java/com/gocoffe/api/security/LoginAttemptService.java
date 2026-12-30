package com.gocoffe.api.security;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import com.github.benmanes.caffeine.cache.Ticker;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.Locale;

@Service
public class LoginAttemptService {

    private static final int MAX_FAILURES_PER_EMAIL = 5;
    private static final int MAX_FAILURES_PER_ADDRESS = 50;
    private static final int MAX_ENTRIES = 10_000;
    private static final int MAX_EMAIL_LENGTH = 254;
    private static final Duration BLOCK_DURATION = Duration.ofMinutes(15);

    private record AttemptKey(String email, String address) {}

    private final Cache<AttemptKey, Integer> failuresByEmail;
    private final Cache<String, Integer> failuresByAddress;


    public LoginAttemptService() {
        this(Ticker.systemTicker());
    }

    // Usado nos testes, para simular a passagem do tempo.
    LoginAttemptService(Ticker ticker) {
        this.failuresByEmail = newCache(ticker);
        this.failuresByAddress = newCache(ticker);
    }

    public boolean isBlocked(String email, String address) {
        return countFailures(failuresByEmail, createKey(email, address)) >= MAX_FAILURES_PER_EMAIL
                || countFailures(failuresByAddress, address) >= MAX_FAILURES_PER_ADDRESS;
    }

    public void recordFailure(String email, String address) {
        // O merge soma em um passo só: erros simultâneos não se perdem.
        failuresByEmail.asMap().merge(createKey(email, address), 1, Integer::sum);
        failuresByAddress.asMap().merge(address, 1, Integer::sum);
    }

    public void recordSuccess(String email, String address) {
        // A contagem do endereço continua: acertar uma conta não libera testar outras.
        failuresByEmail.invalidate(createKey(email, address));
    }

    // ============ Method private =================

    private static AttemptKey createKey(String email, String address) {
        String normalized = email.strip().toLowerCase(Locale.ROOT);

        // Corta textos enormes, que serviriam só para encher a memória.
        if (normalized.length() > MAX_EMAIL_LENGTH) {
            normalized = normalized.substring(0, MAX_EMAIL_LENGTH);
        }

        return new AttemptKey(normalized, address);
    }

    private static <K> int countFailures(Cache<K, Integer> cache, K key) {
        Integer failures = cache.getIfPresent(key);

        return failures == null ? 0 : failures;
    }

    private static <K> Cache<K, Integer> newCache(Ticker ticker) {
        return Caffeine.newBuilder()
                .expireAfterWrite(BLOCK_DURATION)
                .maximumSize(MAX_ENTRIES)
                .ticker(ticker)
                .build();
    }
}
