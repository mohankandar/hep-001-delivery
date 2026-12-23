package org.hep.delivery.api;

import java.time.Instant;

public interface SimulatedClock {
    Instant now();
}
