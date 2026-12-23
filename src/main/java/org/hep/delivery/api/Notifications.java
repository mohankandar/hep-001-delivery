package org.hep.delivery.api;

public interface Notifications {
    boolean notifyIfDue(TrackingId id);
}
