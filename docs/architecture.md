# Architecture

The Windows X-Plane plugin is the simulator adapter. It reads DataRefs and maps pilot-initiated
commands. The Android tablet renders instruments and sends explicit pilot inputs.

Aircraft add-ons expose different custom DataRefs and commands, so Zibo 737, A320 and Embraer
need independent adapters. Generic simulator data is not enough for full FMC/MCDU/MCP support.

VATSIM status is supplemental. Radio frequencies and transponder state should reflect the
simulator/aircraft. Voice remains with a supported VATSIM client such as xPilot.
