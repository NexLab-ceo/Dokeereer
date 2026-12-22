# ToLiss A320 adapter — X-Plane 11

## Scope

This adapter is dedicated to the ToLiss A320. It is separate from the generic X-Plane profile and the Zibo 737 adapter.

Planned pages:
- FCU: selected speed, heading/track, altitude, vertical mode and managed/selected state.
- MCDU: display capture first, then key input only through verified ToLiss commands.
- ECAM: engine indications, warnings and system pages where ToLiss exposes the required values.
- Radios: COM/NAV frequencies, active/standby state and transponder.
- Aircraft systems: only values exposed by the installed ToLiss version.

## DataRef discovery

ToLiss aircraft expose custom namespaces commonly beginning with:
- `AirbusFBW/`
- `toliss_airbus/`

These are namespaces, not a promise that a particular DataRef exists in every version. Do not copy guessed names into the adapter.

Use DataRefTool while the ToLiss A320 is loaded:
1. Open DataRefTool in X-Plane 11.
2. Filter for `AirbusFBW/` and `toliss_airbus/`.
3. Record exact names, types, current values, units and whether each value changes when the corresponding cockpit control is operated.
4. Identify commands separately from DataRefs.
5. For every candidate write, verify the documented command and its effect on the aircraft while parked or in a controlled test.
6. Save the list together with the exact ToLiss aircraft version.

The X-Plane SDK requires the correct DataRef type and path. A stale, missing or wrong-type DataRef may return zero or fail to write; therefore the adapter must check availability and type before use.

## MCDU

A community ToLiss CDU display integration exists for X-Plane and uses ToLiss CDU display data plus a companion plugin. It is a useful research lead, not a dependency or guarantee of compatibility. FlightDeck should implement its own display transport after inspecting the current ToLiss version and licensing/redistribution conditions.

## Safety and activation

- Until discovery is complete, this profile is read-only and exposes no ToLiss-specific controls.
- No guessed FCU, MCDU, ECAM or radio commands.
- No automatic changes to flight guidance, route, thrust or aircraft configuration.
- Enable each command only after its exact identifier, type, range and effect are verified.
- On aircraft/version mismatch or lost connection, fall back to generic telemetry and disable controls.

## Required test evidence

- Exact ToLiss A320 variant and version.
- DataRefTool export or screenshots for the required pages.
- X-Plane Log.txt from a session with the aircraft loaded.
- A mapping table containing path, type, unit, access mode, verification notes and source.
