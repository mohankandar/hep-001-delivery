package org.hep.delivery.api;

import java.util.Optional;

public interface StatusLookup {
    Optional<Status> find(TrackingId id);
}
