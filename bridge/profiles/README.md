# Aircraft profiles

This bridge currently streams generic simulator telemetry only. Add-on-specific functions must be mapped and verified separately.

- Zibo 737: MCP, CDU/FMC, radios and systems require Zibo-specific DataRefs and commands.
- A320: identify the exact add-on before implementing FCU/MCDU/ECAM mappings.
- Embraer: identify the exact aircraft/add-on before implementing autopilot and FMS mappings.

Do not guess command names or writable DataRefs. Keep aircraft-specific writes disabled until documented, range-checked and tested in-simulator.


## ToLiss A320
`toliss-a320.json` is the dedicated discovery profile for the ToLiss A320 on X-Plane 11. It intentionally has no active aircraft-specific commands until exact DataRefs and the installed ToLiss version are verified. See `docs/toliss-a320-adapter.md`.
