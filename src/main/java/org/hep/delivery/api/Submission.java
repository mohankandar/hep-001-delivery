package org.hep.delivery.api;

import java.util.Objects;

public record Submission(SourceId source, DocumentRef document, DestinationRef destination) {
    public Submission {
        Objects.requireNonNull(source);
        Objects.requireNonNull(document);
        Objects.requireNonNull(destination);
    }
}
