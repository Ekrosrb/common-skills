# Approved solution: hold at the top temperature
Approved: 2026-12-21, "ok, 20 minutes is fine"

When the kiln reaches its target it stays there for 20 minutes, then the heater goes off and stays off.

## Acceptance criteria
1. The heater is on below the target and off at or above it.
2. After 20 minutes at the target the heater goes off and doesn't come back on.
3. The log shows temperature, heater state and time held.

## How to test
1 and 2: `pio test -e native`. 1 to 3 on the real board: relay and log while the sensor reads around the
target.
