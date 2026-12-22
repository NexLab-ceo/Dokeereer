package cc.yevqo.flightdeck

import org.junit.Assert.*
import org.junit.Test

class TelemetryParserTest {
    @Test fun parsesValidTelemetry() {
        val result = TelemetryParser.parse("""{"v":1,"type":"telemetry","data":{"ias_kt":142.5,"altitude_ft":8500,"heading_deg":274,"pitch_deg":2.1,"roll_deg":-1.4,"vertical_speed_fpm":650}}""")
        assertNotNull(result)
        assertEquals(142.5, result!!.iasKt!!, 0.001)
        assertEquals(8500.0, result.altitudeFt!!, 0.001)
        assertEquals(274.0, result.headingDeg!!, 0.001)
    }

    @Test fun rejectsWrongVersionAndType() {
        assertNull(TelemetryParser.parse("""{"v":2,"type":"telemetry","data":{}}"""))
        assertNull(TelemetryParser.parse("""{"v":1,"type":"command","data":{}}"""))
    }

    @Test fun rejectsMalformedJson() {
        assertNull(TelemetryParser.parse("{not-json"))
    }

    @Test fun acceptsMissingOptionalFields() {
        val result = TelemetryParser.parse("""{"v":1,"type":"telemetry","data":{"ias_kt":120}}""")
        assertNotNull(result)
        assertEquals(120.0, result!!.iasKt!!, 0.001)
        assertNull(result.altitudeFt)
    }
}

    @Test fun rejectsOutOfRangeValues() {
        val result = TelemetryParser.parse("""{"v":1,"type":"telemetry","data":{"ias_kt":-5,"heading_deg":900,"pitch_deg":2}}""")
        assertNotNull(result)
        assertNull(result!!.iasKt)
        assertNull(result.headingDeg)
        assertEquals(2.0, result.pitchDeg!!, 0.001)
    }

    @Test fun rejectsOversizedPayload() {
        assertNull(TelemetryParser.parse(" ".repeat(8193)))
    }
