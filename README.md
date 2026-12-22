# FlightDeck

Android cockpit companion for X-Plane 11 on Windows.

## Structure
- android/: Kotlin + Jetpack Compose tablet app
- bridge/: C++ X-Plane plugin (requires official X-Plane SDK)
- protocol/: versioned UDP JSON protocol
- docs/: architecture notes

## Planned aircraft
Generic X-Plane aircraft, Zibo 737, A320 add-on and Embraer (exact model-specific adapters required).

## Network
Local Wi-Fi. UDP telemetry port 49050; pilot-initiated control requests port 49051.
