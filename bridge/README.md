# Windows Bridge setup

## Current scope
The plugin is an initial generic telemetry sender. It broadcasts IAS, altitude, heading, pitch, roll and vertical speed to UDP port 49050 on the local network at 10 Hz.

It does **not** yet receive control commands, expose aircraft-specific controls, or implement Zibo/A320/Embraer mappings. The Android controls remain intentionally locked.

## Build prerequisites
- X-Plane 11
- Official X-Plane Plugin SDK headers (XPLM)
- Windows 10/11 and a C++17 compiler (Visual Studio 2022 recommended)
- CMake 3.20+

Configure with the SDK's CHeaders directory:
```powershell
cmake -S bridge -B bridge/build -A x64 -DXPLANE_SDK="C:/X-Plane SDK/CHeaders"
cmake --build bridge/build --config Release
```

Place the resulting `FlightDeckBridge.xpl` in:
`X-Plane 11/Resources/plugins/FlightDeckBridge/64/`

Restart X-Plane and confirm the plugin is enabled in Plugin Admin.

## Network
Connect the Windows PC and Android tablet to the same trusted Wi-Fi network. Allow X-Plane through Windows Firewall for private networks and permit outbound UDP broadcast to port 49050. Avoid public Wi-Fi networks.

The plugin uses broadcast, so some routers/APs with client isolation or broadcast filtering may block packets. In that case, the next iteration should add a configurable tablet IP.

## Safety and compatibility
Generic DataRefs are not a substitute for aircraft-specific values. Validate displayed values in the simulator before relying on them. No flight-control writes are currently implemented.
