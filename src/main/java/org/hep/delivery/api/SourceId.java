package org.hep.delivery.api;

public record SourceId(String value) {
    public SourceId {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Missing SourceId");
        }
    }
}
