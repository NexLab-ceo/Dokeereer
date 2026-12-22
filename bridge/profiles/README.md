# Aircraft profiles

This bridge currently streams generic simulator telemetry only. Add-on-specific functions must be mapped and verified separately.

- Zibo 737: MCP, CDU/FMC, radios and systems require Zibo-specific DataRefs and commands.
- A320: identify the exact add-on before implementing FCU/MCDU/ECAM mappings.
- Embraer: identify the exact aircraft/add-on before implementing autopilot and FMS mappings.

Do not guess command names or writable DataRefs. Keep aircraft-specific writes disabled until documented, range-checked and tested in-simulator.
