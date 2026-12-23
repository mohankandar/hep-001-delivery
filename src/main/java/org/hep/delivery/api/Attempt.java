package org.hep.delivery.api;

import java.time.Instant;
import java.util.Objects;

public record Attempt(int number, Instant started, Instant finished, DeliveryResult result) {
    public Attempt {
        Objects.requireNonNull(result);
        if (number < 1 || finished.isBefore(started)) {
            throw new IllegalArgumentException("Invalid attempt");
        }
    }
}
