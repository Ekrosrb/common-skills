# Approved solution: refunds
Approved: 2026-12-21, "yes, partial refunds too"

`POST /invoices/:id/refunds` with `{"amount": <cents>}` gives back part or all of a paid invoice through
PayGate and adds the amount to `refunded`.

## Acceptance criteria
1. A paid invoice can be refunded in full or in parts, never above what was paid.
2. An invoice that isn't paid can't be refunded.
3. If PayGate refuses, `refunded` doesn't change.
4. The refund shows up in PayGate on the original charge.

## How to test
1 to 3: unit tests. 1 and 4 end to end: integration run with a Postgres that has `db/schema.sql` and a
PayGate account; `test/integration` has to be written.
