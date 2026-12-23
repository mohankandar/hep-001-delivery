package org.hep.delivery.api;

public record TrackingId(String value) {
    public TrackingId {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Missing TrackingId");
        }
    }
}
