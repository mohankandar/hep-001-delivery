package org.hep.delivery.api;

import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class ContractTest {
    private final TrackingId id = new TrackingId("T1");
    private final Submission request = new Submission(new SourceId("S1"),
            new DocumentRef("doc"), new DestinationRef("dest"));

    @Test
    void identity() {
        assertThrows(IllegalArgumentException.class, () -> new TrackingId(" "));
        assertThrows(IllegalArgumentException.class, () -> new SourceId(null));
        assertThrows(IllegalArgumentException.class, () -> new DocumentRef(""));
        assertThrows(IllegalArgumentException.class, () -> new DestinationRef("\t"));
        assertThrows(NullPointerException.class, () -> new Submission(request.source(), null, request.destination()));
        assertNotEquals(new TrackingId("t1"), id);
    }

    @Test
    void linkage() {
        assertThrows(IllegalArgumentException.class, () -> new Transaction(id, request, Optional.of(id)));
        var child = new Transaction(new TrackingId("T2"), request, Optional.of(id));
        assertEquals(id, child.parent().orElseThrow());
        assertEquals(request, child.submission());
    }

    @Test
    void policy() {
        var delays = new ArrayList<>(List.of(Duration.ofMinutes(5), Duration.ofMinutes(10)));
        var policy = new RetryPolicy(delays);
        delays.clear();
        assertEquals(RetryPolicy.standard(), policy);
        assertEquals(3, policy.maxAttempts());
        assertEquals(1, new RetryPolicy(List.of()).maxAttempts());
        assertThrows(IllegalArgumentException.class, () -> new RetryPolicy(List.of(Duration.ofSeconds(-1))));
        assertThrows(UnsupportedOperationException.class, () -> policy.delays().clear());
    }

    @Test
    void snapshots() {
        var now = Instant.EPOCH;
        assertThrows(IllegalArgumentException.class, () -> new Attempt(0, now, now, DeliveryResult.SUCCESS));
        assertThrows(IllegalArgumentException.class, () -> new Attempt(1, now, now.minusSeconds(1), DeliveryResult.SUCCESS));
        var attempts = new ArrayList<>(List.of(new Attempt(1, now, now, DeliveryResult.SUCCESS)));
        var status = new Status(new Transaction(id, request, Optional.empty()), 2,
                DeliveryState.DELIVERED, attempts, Optional.empty());
        attempts.clear();
        assertEquals(1, status.history().size());
        assertThrows(UnsupportedOperationException.class, () -> status.history().clear());
    }
}
