# Document delivery contracts

Java 21, one Maven artifact, JUnit 5. Run `mvn -B -ntp clean verify`.
Only API types and contract tests exist initially. Promotion additionally runs
`python3 .github/verify.py`. The inventory reserves ordinary, non-parameterized
JUnit method names for required cases, including integration and end-to-end tests.
Extend it as mandatory coverage grows. A bootstrap build alone cannot pass promotion.

## Collaboration through org.hep.delivery.api

Use synthetic references, in-memory data and injected nondecreasing time only.
No business eligibility, external calls, real files or background scheduling.
Identifiers are opaque, case-sensitive, nonblank strings. Missing objects raise
NullPointerException, malformed values and conflicts raise IllegalArgumentException.
Unknown execution IDs raise NoSuchElementException. Illegal transitions raise
IllegalStateException. Lookup returns empty for unknown IDs.

* submission.InMemoryRegistry() implements SubmissionRegistry. Atomically bind
  source to one immutable original transaction (empty parent). Exact replay
  returns it even after completion. Reject a changed document or destination.
  Generate globally unique IDs (UUIDs, separate original and retry prefixes).
* Caller passes that result to retry.DeliveryRunner(SimulatedClock, SimulatedTransport,
  RetryPolicy, StatusSink), implementing DeliveryExecution. register is idempotent
  for the identical original. Reject conflicting IDs and externally supplied children.
  The caller drives executeIfDue, one claim per invocation. False means no claim.
* status.StatusStore() implements StatusSink and StatusLookup. Publish full snapshots
  synchronously in transaction order starting at READY version 0, increment by one
  per transition. Validate identity, due time, state and append-only history.
  Exact replay of an observed version is a no-op. Reject gaps, changes and illegal edges.
  Preserve immutable source, document, destination and any immediate parent.
* status.CallbackRunner(StatusLookup, SimulatedClock, CompletionCallback, RetryPolicy)
  implements Notifications. Drive notifyIfDue separately. Only terminal snapshots
  qualify. Claim once per tracking ID at a time, return true for an attempted callback.
  False callback result or exception schedules independent retry from completion
  using its own policy. Stop on success or exhaustion. Use tracking ID as receiver
  idempotency key. Never invoke delivery from notification code.

## Execution transitions

READY (immediate) or WAITING (now >= due) -> IN_FLIGHT -> one of

| Result | State |
| --- | --- |
| SUCCESS | DELIVERED |
| PERMANENT | FAILED |
| UNCERTAIN or transport exception | UNCERTAIN |
| RETRYABLE | WAITING with remaining budget, otherwise EXHAUSTED |

Append one completed Attempt only on exit from IN_FLIGHT, numbered from 1.
Delay after failure n is delays[n-1] from its finish, default 5 then 10 minutes.
No sleeping. Only WAITING carries due, retained while SUSPENDED from WAITING.
READY or WAITING -> SUSPENDED -> prior state, preserving eligibility.
READY, WAITING or SUSPENDED -> CANCELLED. Reject controls during flight.
DELIVERED, FAILED, UNCERTAIN, EXHAUSTED and CANCELLED are terminal.

Only EXHAUSTED permits manualRetry. Caller supplies a nonblank externally
authorized operation ID. Atomically deduplicate by (parent ID, operation ID).
Create a distinct READY child with unchanged submission, fresh budget and immediate
parent link. Keep original registry mapping. Use the same execution path.

Serialize state and claims per ID, including control races. Publish IN_FLIGHT
before invoking transport. Never hold global locks across calls. Publish final
outcome before any further claim. On sink failure block further execution until
the pending snapshot is reconciled, never resend to repair status. Simulators
must be deterministic for supplied inputs. Independent IDs can progress concurrently.
