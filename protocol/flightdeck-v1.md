# FlightDeck UDP protocol v1

UTF-8 JSON datagrams over local Wi-Fi. Bridge telemetry destination: tablet UDP port 49050.
Tablet control requests target bridge UDP port 49051.

Telemetry:
```json
{"v":1,"type":"telemetry","seq":42,"aircraft":"generic","data":{"ias_kt":142.5,"altitude_ft":8500,"heading_deg":274,"pitch_deg":2.1,"roll_deg":-1.4,"vertical_speed_fpm":650}}
```

Pilot command:
```json
{"v":1,"type":"command","id":7,"name":"ap_heading_set","value":270}
```

Validate version, type, sequence and all writable ranges. Unknown commands are rejected.
Aircraft-specific commands are exposed only by the matching profile. No autonomous flight-control actions.


## Implementation status
The current bridge sends generic telemetry only. The Android app listens on UDP 49050. UDP 49051 is reserved for future pilot-initiated control requests; no command receiver or aircraft control writes are implemented yet. Do not send control datagrams until a validated aircraft profile is available.
