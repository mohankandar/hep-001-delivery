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

    @Test
    void identifierErrors() {
        for (String raw : new String[] { null, "", " ", "\t" }) {
            assertThrows(IllegalArgumentException.class, () -> new TrackingId(raw));
            assertThrows(IllegalArgumentException.class, () -> new SourceId(raw));
            assertThrows(IllegalArgumentException.class, () -> new DestinationRef(raw));
            assertThrows(IllegalArgumentException.class, () -> new DocumentRef(raw));
            assertThrows(IllegalArgumentException.class, () -> DeliveryExecution.requireAuthorizationId(raw));
        }
        assertEquals(" Op ", DeliveryExecution.requireAuthorizationId(" Op "));
        assertThrows(NullPointerException.class, () -> new Transaction(null, request, Optional.empty()));
        assertThrows(NullPointerException.class, () -> new RetryPolicy(java.util.Arrays.asList(Duration.ZERO, null)));
    }

    @Test
    void terminalOutcomes() {
        assertEquals(java.util.Set.of(DeliveryState.DELIVERED, DeliveryState.FAILED,
                        DeliveryState.EXHAUSTED, DeliveryState.UNCERTAIN),
                java.util.Arrays.stream(DeliveryState.values()).filter(DeliveryState::terminal)
                        .collect(java.util.stream.Collectors.toSet()));
        assertEquals(7, DeliveryState.values().length);
    }

    @Test
    void publicationContract() throws NoSuchMethodException {
        var transaction = new Transaction(id, request, Optional.empty());
        var done = new Attempt(1, Instant.EPOCH, Instant.EPOCH, DeliveryResult.SUCCESS);
        var snapshot = new Status(transaction, 2, DeliveryState.DELIVERED, List.of(done), Optional.empty());
        var lost = new IllegalStateException("Missing acknowledgement");
        var failure = new PublicationException(snapshot, lost);
        assertSame(snapshot, failure.pending());
        assertSame(lost, failure.getCause());
        assertThrows(NullPointerException.class, () -> new PublicationException(null, lost));
        assertThrows(IllegalArgumentException.class,
                () -> new Status(transaction, -1, DeliveryState.READY, List.of(), Optional.empty()));
        assertEquals(boolean.class, DeliveryExecution.class
                .getMethod("recoverPublication", TrackingId.class).getReturnType());
    }
}
