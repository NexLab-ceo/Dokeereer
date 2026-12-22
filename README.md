# FlightDeck

Android cockpit companion for X-Plane 11 on Windows. The tablet and simulator PC communicate over a trusted local Wi-Fi network.

## Repository layout
- `android/` — Kotlin + Jetpack Compose tablet app
- `bridge/` — C++ X-Plane plugin (requires the official X-Plane SDK)
- `protocol/` — versioned UDP JSON protocol
- `docs/` — architecture notes

## Current implementation
- Android app listens for UDP telemetry on port 49050.
- The cockpit screen displays IAS, altitude, heading, pitch, roll and vertical speed from incoming packets.
- A 2-second receive timeout marks the link disconnected when telemetry stops.
- Generic Windows X-Plane bridge source is provided. It broadcasts generic simulator telemetry at 10 Hz.
- Unit tests cover telemetry envelope parsing.

## Not implemented yet
- Aircraft-specific Zibo 737, A320 and Embraer adapters.
- MCP/FCU, CDU/MCDU, radios, transponder and system controls.
- Command receiver on UDP 49051. This port is reserved only; the bridge does not listen for commands.
- VATSIM data integration.

Controls are intentionally not active until exact aircraft mappings are documented and tested. Generic simulator values must be compared with the cockpit instruments before use.

## Android
Open the `android/` directory in Android Studio (AGP 8.7.3, Kotlin 2.0.21, compile SDK 35). Run unit tests with:

```bash
gradle test
```

Install the app on the Android tablet. Grant local-network access if Android prompts for it.

## Windows Bridge
See [bridge/README.md](bridge/README.md). Build requires the official X-Plane SDK and a 64-bit C++17 toolchain. The Android tablet and PC must be on the same trusted Wi-Fi network. Windows Firewall must allow X-Plane's UDP broadcast on port 49050 on private networks.

## Network
- Telemetry: UDP 49050 (bridge → tablet, broadcast)
- Reserved control channel: UDP 49051 (not implemented)

Do not use the app as a certified flight instrument or as a substitute for the aircraft's own displays.
