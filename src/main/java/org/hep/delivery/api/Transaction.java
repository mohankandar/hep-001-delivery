package org.hep.delivery.api;

import java.util.Objects;
import java.util.Optional;

public record Transaction(TrackingId id, Submission submission, Optional<TrackingId> parent) {
    public Transaction {
        Objects.requireNonNull(id);
        Objects.requireNonNull(submission);
        Objects.requireNonNull(parent);
        if (parent.filter(id::equals).isPresent()) {
            throw new IllegalArgumentException("Self link");
        }
    }
}
