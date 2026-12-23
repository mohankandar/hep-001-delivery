package org.hep.delivery.api;

public interface StatusSink {
    /** Atomically accept the next valid version or acknowledge an exact replay without side effects. */
    void record(Status snapshot);
}
