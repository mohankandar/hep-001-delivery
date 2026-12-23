package org.hep.delivery.api;

public record DestinationRef(String value) {
    public DestinationRef {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Missing DestinationRef");
        }
    }
}
