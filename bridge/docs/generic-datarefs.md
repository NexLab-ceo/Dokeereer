# Generic telemetry DataRefs

The current generic bridge reads these simulator DataRefs:

| Field | DataRef | Conversion |
|---|---|---|
| IAS | `sim/flightmodel/position/indicated_airspeed` | m/s to knots |
| Altitude | `sim/flightmodel/position/elevation` | metres to feet |
| Heading | `sim/flightmodel/position/psi` | degrees |
| Pitch | `sim/flightmodel/position/theta` | degrees |
| Roll | `sim/flightmodel/position/phi` | degrees |
| Vertical speed | `sim/flightmodel/position/vh_ind_fpm` | feet/minute |

These are generic simulator values, not guaranteed aircraft display values. They must be cross-checked against the X-Plane cockpit instruments before operational use. Some add-ons override or expose more accurate custom DataRefs.

## Add-on adapter policy

Never infer custom DataRef names from aircraft names. Record the source, units, read/write access, valid range and tested aircraft version for every mapping. For commands, document the exact X-Plane command path and test it with the aircraft parked before enabling it in the tablet UI.
