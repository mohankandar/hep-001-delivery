package org.hep.delivery.api;

public enum DeliveryState {
    READY, IN_FLIGHT, WAITING, DELIVERED, FAILED, EXHAUSTED, UNCERTAIN;

    public boolean terminal() {
        return switch (this) {
            case DELIVERED, FAILED, EXHAUSTED, UNCERTAIN -> true;
            case READY, IN_FLIGHT, WAITING -> false;
        };
    }
}
