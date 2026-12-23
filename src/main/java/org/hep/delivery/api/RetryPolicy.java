package org.hep.delivery.api;

import java.time.Duration;
import java.util.List;

public record RetryPolicy(List<Duration> delays) {
    public RetryPolicy {
        delays = List.copyOf(delays);
        if (delays.stream().anyMatch(Duration::isNegative)) {
            throw new IllegalArgumentException("Negative delay");
        }
    }

    public int maxAttempts() {
        return delays.size() + 1;
    }

    public static RetryPolicy standard() {
        return new RetryPolicy(List.of(Duration.ofMinutes(5), Duration.ofMinutes(10)));
    }
}
