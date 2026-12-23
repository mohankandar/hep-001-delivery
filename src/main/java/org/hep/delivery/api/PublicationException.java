package org.hep.delivery.api;

import java.util.Objects;

/** The runner retained this version for replay. The store may already have accepted it. */
public final class PublicationException extends IllegalStateException {
    private final Status pending;

    public PublicationException(Status pending, RuntimeException cause) {
        super("Status acknowledgement missing", Objects.requireNonNull(cause));
        this.pending = Objects.requireNonNull(pending);
    }

    public Status pending() {
        return pending;
    }
}
