package org.hep.delivery.api;

public record DocumentRef(String value) {
    public DocumentRef {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Missing DocumentRef");
        }
    }
}
