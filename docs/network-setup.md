# Network setup

1. Connect the Windows PC and Android tablet to the same Wi-Fi/LAN.
2. Allow the FlightDeck Bridge plugin through Windows Firewall on the Private network.
3. Allow inbound UDP to tablet port 49050.
4. Configure the bridge destination to the tablet's LAN IPv4 address if directed broadcast is blocked by the router.
5. Keep the network private. Do not expose telemetry or the reserved control port to the public internet.

## Current implementation limitation

The current bridge uses IPv4 broadcast to UDP 49050. Some access points block client-to-client traffic or broadcast forwarding. In that case the Android app will show NO DATA; this is a network delivery limitation, not proof that X-Plane DataRefs are unavailable.

UDP 49051 is reserved. The current bridge does not accept or execute control commands. Do not open it in the firewall.

## Troubleshooting

- Confirm both devices are on the same subnet and not on a guest Wi-Fi network.
- Disable AP/client isolation for the private LAN.
- Check Windows Defender Firewall rules for the plugin host process.
- Confirm the plugin is enabled in X-Plane's Plugins menu and inspect Log.txt for load errors.
- If telemetry is received but values stay zero, verify the DataRefs in DataRefTool or the X-Plane DataRef editor.
