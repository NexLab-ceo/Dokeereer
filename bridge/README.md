# FlightDeck X-Plane 11 Bridge

This is a Windows x64 X-Plane plugin source project. It requires the official X-Plane SDK; the SDK is not vendored in this repository.

## Build

Install Visual Studio Build Tools with the C++ workload and CMake 3.20+.

```powershell
cmake -S bridge -B build -DXPLANE_SDK="C:/X-Plane SDK/CHeaders" -DFLIGHTDECK_TABLET_IP="192.168.1.50"
cmake --build build --config Release
```

Replace the example IPv4 address with the tablet's address on the same LAN. To use IPv4 broadcast instead, omit `FLIGHTDECK_TABLET_IP` or set it to `255.255.255.255`. Broadcast can be blocked by Wi-Fi access points; unicast is generally more reliable.

The resulting `FlightDeckBridge.xpl` must be installed in an X-Plane plugin directory, for example:

`X-Plane 11/Resources/plugins/FlightDeckBridge/64/win.xpl`

Create the directory structure expected by your X-Plane SDK/plugin packaging setup and place the built binary as `win.xpl`.

## Current behavior

- Registers a flight-loop callback at approximately 10 Hz.
- Reads generic simulator IAS, altitude, heading, pitch, roll and vertical speed DataRefs.
- Converts IAS to knots and altitude to feet.
- Sends protocol v1 JSON telemetry to tablet UDP port 49050.
- Does not receive or execute control commands.
- Does not yet load aircraft profile manifests at runtime.

## Before using

1. Confirm the tablet and PC are on the same trusted private network.
2. Allow the X-Plane process through Windows Firewall for outbound UDP.
3. Allow inbound UDP 49050 on the tablet if Android or a firewall prompts.
4. Verify each generic value against the aircraft's own instruments.
5. Check X-Plane's `Log.txt` if the plugin does not load.

See [network setup](../docs/network-setup.md) and [verification checklist](../docs/verification-checklist.md).

This bridge is experimental and is not a certified flight instrument.
