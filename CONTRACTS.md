# Document delivery contracts

Java 21, one Maven artifact, JUnit 5. Run `mvn -B -ntp clean verify`.
Only API types and contract tests exist initially. Promotion additionally runs
`python3 .github/verify.py`. The inventory reserves ordinary, non-parameterized
JUnit method names for required cases, including integration and end-to-end tests.
Extend it as mandatory coverage grows. A bootstrap build alone cannot pass promotion.

## Collaboration through org.hep.delivery.api

Use synthetic references, in-memory data and injected nondecreasing time only.
No business eligibility, external calls, real files or background scheduling.
An engine has exactly one shared instance of each component below for its lifetime.
All callers use that set, including concurrent and manual operations. Separate
engines and processes do not share claims. Use deterministic simulated adapters.
Only pass originals returned by this engine's registry into its runner.

* submission.InMemoryRegistry() implements SubmissionRegistry. Atomically bind
  source to one immutable original transaction (empty parent). Exact replay
  returns it even after completion. Reject a changed document or destination.
  Generate globally unique IDs (UUIDs, separate original and retry prefixes).
* retry.DeliveryRunner(SimulatedClock, SimulatedTransport, RetryPolicy, StatusSink)
  implements DeliveryExecution. Register each original idempotently. Reject
  conflicting IDs or supplied children. Own eligibility, exact due instants,
  attempt limits, atomic claims, transport and publication recovery.
* status.StatusStore() implements StatusSink and StatusLookup. Accept full
  snapshots atomically per ID. Validate structure as below. Keep immutable
  source, document, destination and parent. Lookup exposes committed versions only.
* status.CallbackRunner(StatusLookup, SimulatedClock, CompletionCallback, RetryPolicy)
  implements Notifications. Each committed terminal state creates exactly one
  notification obligation keyed by tracking ID, even on replay. Callers drive
  notifyIfDue separately. Atomically claim at most one invocation per ID at a time.
  Return true only for an attempted callback. Start immediately on eligibility.
  False callback result or exception schedules independent retry from completion
  using its own policy. Stop on success or exhaustion. The receiver deduplicates
  by tracking ID for lost acknowledgements. Never invoke delivery from callbacks.

## Execution and structural checks

READY (immediate) or WAITING (now >= due) -> IN_FLIGHT -> one of

| Result | State |
| --- | --- |
| SUCCESS | DELIVERED |
| PERMANENT | FAILED |
| UNCERTAIN or transport exception | UNCERTAIN |
| RETRYABLE | WAITING with remaining budget, otherwise EXHAUSTED |

DELIVERED, FAILED, EXHAUSTED and UNCERTAIN are terminal. No outgoing edges.
The runner alone checks claim time, budget and exact delay. For failure n use
delays[n-1] from finish (default 5 then 10 minutes). Empty delays mean one
attempt. Use clocks and schedules whose sums fit Instant. No sleeping.

The store requires READY version 0 with empty history, then consecutive versions.
Only WAITING carries due, at or after the last finish. Enforce the table, allowing
either structural RETRYABLE edge without guessing policy. Preserve every prior
attempt. Append exactly one on leaving IN_FLIGHT, numbered from 1, with matching
result and nondecreasing times. The next start cannot precede the previous due.
Acknowledge identical replay of any observed version without changing current
state. Reject conflicting versions, gaps, altered identity and invalid edges.
Snapshot construction alone does not validate transitions.

## Publication and recovery

Serialize decisions per tracking ID. Independent IDs must progress concurrently.
Never hold global locks across calls. Reserve the next immutable snapshot and
phase before synchronous record. Only one owner may publish, recover or send at
a time for that ID. While busy, competing execution or recovery returns false.
On a sink RuntimeException retain the snapshot and throw PublicationException
with that snapshot and original cause. Block new claims and child creation on
the affected ID while pending. executeIfDue reports the pending exception.
A rejected invalid version must stay blocked, never advance or skip it.

Call recoverPublication(id) using the ID in the exception's pending transaction.
Replay exactly that version, even if the store accepted it but acknowledgement
was lost. Return true on acknowledgement and clear pending atomically. Repeated
failure retains the same version and throws again. Return false if no pending
work exists. Recovery itself never sends or creates a claim.

| Pending phase | After acknowledgement |
| --- | --- |
| Original or child READY | Normal execution is eligible. Repeating registration or the same manual operation may also repair this initial publication and return the existing identity. |
| IN_FLIGHT before send | Retain the unsent claim. The next executeIfDue consumes it exactly once without another claim or increment. |
| Completed attempt | Retain the outcome, history and original due if any. Never repeat that attempt. Only a subsequent eligible WAITING attempt can send again. |

Publish IN_FLIGHT before transport. Preserve the transport result before final
publication. A sink failure is not a transport failure. executeIfDue returns true
only for a send completed with acknowledged publication, otherwise false if no
send is due or available. Publication errors take precedence over this return.
Recovery requires the same live in-memory engine. Process loss discards state,
deduplication and pending work. No durable crash recovery is provided.

## Manual operations

Only the consuming application authorizes a manual operation. Use
DeliveryExecution.requireAuthorizationId to validate the opaque operation key.
Only EXHAUSTED permits manualRetry. Atomically bind (parent ID, operation ID)
before child publication. Same-key callers converge on the same child, including
after a lost acknowledgement. Distinct keys can create distinct children.
Each child starts READY with a new tracking ID, immediate parent link, unchanged
submission and fresh configured budget. Keep original mapping and parent history.
Use the same execution pipeline. UNCERTAIN forbids both automatic and direct
manual retry. The caller must reconcile externally before a separate new delivery.

## Errors

Raw identifiers including operation keys are case-sensitive and preserved verbatim.
Null or blank strings, malformed values, conflicting keys or versions and supplied
children raise IllegalArgumentException. Missing typed objects or list elements
raise NullPointerException. Unknown tracking IDs raise NoSuchElementException for
runner and notification operations, while lookup returns Optional.empty().
Illegal transitions, version gaps and ineligible manual operations raise
IllegalStateException. A pending publication uses the more specific exception above.
