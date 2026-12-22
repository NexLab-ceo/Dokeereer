# FlightDeck verification checklist

## Android
- [ ] App installs and launches on Android 13+.
- [ ] Landscape layout fits the tablet without clipped panels.
- [ ] Invalid JSON and unknown protocol versions are ignored.
- [ ] Valid telemetry updates all displayed values.
- [ ] No packets for 2 seconds changes status to NO DATA.
- [ ] Leaving the activity closes the UDP socket.

## X-Plane Bridge
- [ ] Plugin loads on X-Plane 11 Windows x64.
- [ ] Plugin unloads without leaving a socket open.
- [ ] Generic IAS, altitude, heading, pitch, roll and VSI match the simulator.
- [ ] UDP packets arrive at the tablet at approximately 10 Hz.
- [ ] Wi-Fi broadcast restrictions are documented for the test network.

## Aircraft profiles
- [ ] Generic profile is read-only.
- [ ] Aircraft-specific profile only activates after verified identity match.
- [ ] Every add-on mapping is checked against the installed version.
- [ ] Commands remain disabled until explicit pilot action and validation exist.

## VATSIM
- [ ] COM/NAV/XPDR values are read from the simulator/aircraft, not guessed from a public feed.
- [ ] VATSIM network status is clearly separated from simulator radio state.
- [ ] Voice remains in the user's VATSIM pilot client.
