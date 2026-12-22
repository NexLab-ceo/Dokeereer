# Aircraft adapter architecture

## Why adapters are separate

The generic X-Plane profile exposes simulator-level telemetry only. Add-ons can publish custom DataRefs and commands, and those identifiers can change between aircraft versions. FlightDeck must never guess an add-on mapping or write to a guessed DataRef.

## Adapter contract

Each adapter must declare:
- stable profile id and display name;
- aircraft/add-on and supported version range;
- read-only DataRefs with expected XPLM type and unit;
- commands with exact command paths and pilot-facing labels;
- writable values only where the add-on documents a supported command or writable DataRef;
- validation range, units, and a safe unavailable state;
- source URL and verification date for every mapping.

Unknown or mismatched aircraft versions remain in generic read-only mode.

## Planned adapters

| Profile | Status | Notes |
|---|---|---|
| Generic X-Plane 11 | Read-only foundation | Simulator DataRefs only |
| Zibo 737 | Pending verification | Custom FMC/MCP/radio mappings must be checked against installed Zibo version |
| ToLiss A320 | Discovery profile added | Exact variant/version and DataRefs still need verification |
| Embraer | Pending identification | Exact aircraft model/add-on is not yet known |

## Implementation order

1. Detect aircraft identity and expose the generic profile.
2. Add verified read-only aircraft-specific telemetry.
3. Add display-only radio/FMS pages.
4. Add pilot-initiated commands behind explicit validation.
5. Test each adapter in-sim before enabling its controls.

## Safety boundary

No adapter may autonomously change heading, altitude, speed, route, thrust, or configuration. Loss of connection disables command transmission. Never infer a command from a label or a similar aircraft's mapping.


## ToLiss A320
See [ToLiss adapter discovery](toliss-a320-adapter.md) and [DataRef capture template](toliss-dataref-capture-template.md). The profile remains read-only until exact mappings are verified.
