package org.hep.delivery.api;

import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

public record Status(Transaction transaction, long version, DeliveryState state,
                     List<Attempt> history, Optional<Instant> due) {
    public Status {
        Objects.requireNonNull(transaction);
        Objects.requireNonNull(state);
        Objects.requireNonNull(due);
        history = List.copyOf(history);
        if (version < 0) {
            throw new IllegalArgumentException("Negative version");
        }
    }
}
