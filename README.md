# FlightDeck

Android cockpit companion for X-Plane 11 on Windows. The tablet and simulator PC communicate over a trusted local Wi-Fi network.

## Repository layout
- `android/` — Kotlin + Jetpack Compose tablet app
- `bridge/` — C++ X-Plane plugin (requires the official X-Plane SDK)
- `bridge/profiles/` — versioned aircraft profile manifests
- `protocol/` — versioned UDP JSON protocol
- `docs/` — architecture, network setup and verification notes

## Current implementation
- Android app listens for UDP telemetry on port 49050.
- Cockpit screen displays IAS, altitude, heading, pitch, roll and vertical speed from incoming packets.
- A 2-second receive timeout marks the link disconnected when telemetry stops.
- Telemetry parser rejects oversized payloads, malformed envelopes and out-of-range numeric values.
- Generic Windows X-Plane bridge source sends simulator telemetry at 10 Hz.
- Bridge destination can be configured as broadcast or a tablet's LAN IPv4 address at CMake configure time.
- Unit tests cover valid and invalid telemetry envelopes and value ranges.

## Aircraft profiles
- Generic X-Plane 11 is the read-only fallback.
- Zibo 737 has a disabled profile manifest awaiting version-specific DataRef verification.
- ToLiss A319 has a dedicated discovery profile; aircraft-specific controls remain disabled pending exact version and DataRef verification.
- Embraer manifest remains blocked until the exact model/add-on is identified.
- No aircraft-specific controls are enabled.

See [aircraft adapter architecture](docs/aircraft-adapters.md).

## Not implemented yet
- Verified Zibo 737, A320 and Embraer adapters.
- MCP/FCU, CDU/MCDU, radios, transponder and system controls.
- Command receiver on UDP 49051. This port is reserved only; the bridge does not listen for commands.
- VATSIM data integration.

Controls are intentionally not active until exact aircraft mappings are documented and tested. Generic simulator values must be compared with the cockpit instruments before use.

## Android
Open the `android/` directory in Android Studio (AGP 8.7.3, Kotlin 2.0.21, compile SDK 35). Run unit tests with:

```bash
gradle test
```

Install the app on the Android tablet.

## Windows Bridge
See [bridge/README.md](bridge/README.md). Build requires the official X-Plane SDK and a 64-bit C++17 toolchain. Configure the tablet destination:

```powershell
cmake -S bridge -B build -DXPLANE_SDK="C:/X-Plane SDK/CHeaders" -DFLIGHTDECK_TABLET_IP="192.168.1.50"
cmake --build build --config Release
```

Replace the example address with the tablet's actual LAN IPv4 address. Leave the default 255.255.255.255 to use broadcast, noting that some Wi-Fi access points block it. See [network setup](docs/network-setup.md).

## Network
- Telemetry: UDP 49050 (bridge → tablet)
- Reserved control channel: UDP 49051 (not implemented)

Do not use the app as a certified flight instrument or as a substitute for the aircraft's own displays.

ToLiss mapping workflow: [adapter guide](docs/toliss-a319-adapter.md) · [DataRef capture template](docs/toliss-dataref-capture-template.md)
