package org.hep.delivery.api;

public interface StatusSink {
    void record(Status snapshot);
}
