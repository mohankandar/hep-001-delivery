package org.hep.delivery.api;

public interface DeliveryExecution {
    void register(Transaction original);
    boolean executeIfDue(TrackingId id);
    void cancel(TrackingId id);
    void suspend(TrackingId id);
    void resume(TrackingId id);
    Transaction manualRetry(TrackingId exhausted, String authorizationId);
}
