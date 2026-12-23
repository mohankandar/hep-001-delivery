package org.hep.delivery.api;

/** One shared runner per engine. Publication failures retain the exact pending snapshot. */
public interface DeliveryExecution {
    /** Repeat with the same original to recover an unacknowledged registration. */
    void register(Transaction original);

    /** True only when this invocation sent an attempt. Never bypass pending publication. */
    boolean executeIfDue(TrackingId id);

    /**
     * Re-publish the pending version without calling transport or taking a new claim.
     * Return true on acknowledgement, false if nothing is pending.
     * A recovered pre-send claim belongs to the next executeIfDue call for this ID.
     * @throws PublicationException if acknowledgement is still missing
     */
    boolean recoverPublication(TrackingId id);

    /** Only an exhausted parent qualifies. Repeat the same pair to retrieve the same child. */
    Transaction manualRetry(TrackingId exhausted, String authorizationId);

    /** Validate syntax only. The caller alone authorizes this operation. */
    static String requireAuthorizationId(String value) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException("Missing authorization ID");
        }
        return value;
    }
}
