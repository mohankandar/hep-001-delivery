package org.hep.delivery.api;

public interface SimulatedTransport {
    DeliveryResult send(Transaction transaction, int attemptNumber);
}
