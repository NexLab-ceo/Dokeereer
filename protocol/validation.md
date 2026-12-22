# FlightDeck protocol v1 — validation notes

## Telemetry envelope
- `v`: integer, must equal 1
- `type`: must equal `telemetry`
- `data`: object
- Numeric fields are optional; missing or non-numeric values must be treated as unavailable.
- The receiver ignores malformed JSON and unsupported envelopes.
- Telemetry is sent over UDP port 49050.

## Reserved command envelope
- `v`: integer, must equal 1
- `type`: `command`
- `id`: unique request identifier
- `name`: allow-listed command identifier
- `value`: numeric or boolean value according to the profile

UDP port 49051 is reserved. The current bridge does not listen on it. Do not send control requests to the current implementation.

## Safety
Every future command must be explicitly initiated by the pilot, checked against an allow-list, validated against aircraft-specific bounds and acknowledged with a result. Unknown or unsupported commands must be rejected. No automatic flight-control actions are permitted.
