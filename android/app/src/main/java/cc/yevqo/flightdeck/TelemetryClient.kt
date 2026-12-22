package cc.yevqo.flightdeck

import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.json.JSONObject
import java.net.DatagramPacket
import java.net.DatagramSocket
import java.net.SocketTimeoutException

data class FlightTelemetry(
    val iasKt: Double? = null,
    val altitudeFt: Double? = null,
    val headingDeg: Double? = null,
    val pitchDeg: Double? = null,
    val rollDeg: Double? = null,
    val verticalSpeedFpm: Double? = null
)

object TelemetryParser {
    fun parse(raw: String): FlightTelemetry? {
        if (raw.length > 8192) return null
        return try {
            val root = JSONObject(raw)
            if (root.optInt("v") != 1 || root.optString("type") != "telemetry") return null
            val data = root.optJSONObject("data") ?: return null
            FlightTelemetry(
                data.number("ias_kt", 0.0, 1000.0),
                data.number("altitude_ft", -2000.0, 60000.0),
                data.number("heading_deg", 0.0, 360.0),
                data.number("pitch_deg", -90.0, 90.0),
                data.number("roll_deg", -180.0, 180.0),
                data.number("vertical_speed_fpm", -20000.0, 20000.0)
            )
        } catch (_: Exception) { null }
    }

    private fun JSONObject.number(key: String, min: Double, max: Double): Double? {
        if (!has(key) || isNull(key)) return null
        val value = optDouble(key, Double.NaN)
        return value.takeIf { it.isFinite() && it in min..max }
    }
}

class TelemetryClient(private val port: Int = 49050) {
    private val mutableTelemetry = MutableStateFlow(FlightTelemetry())
    val telemetry: StateFlow<FlightTelemetry> = mutableTelemetry
    private val mutableConnected = MutableStateFlow(false)
    val connected: StateFlow<Boolean> = mutableConnected
    private var scope: CoroutineScope? = null
    private var job: Job? = null
    @Volatile private var socket: DatagramSocket? = null

    fun start() {
        if (job?.isActive == true) return
        val receiverScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
        scope = receiverScope
        job = receiverScope.launch {
            try {
                DatagramSocket(port).use { udp ->
                    socket = udp
                    udp.soTimeout = 2000
                    val buffer = ByteArray(8192)
                    while (isActive) {
                        try {
                            val packet = DatagramPacket(buffer, buffer.size)
                            udp.receive(packet)
                            val raw = String(packet.data, packet.offset, packet.length, Charsets.UTF_8)
                            val parsed = TelemetryParser.parse(raw) ?: continue
                            mutableTelemetry.value = parsed
                            mutableConnected.value = true
                        } catch (_: SocketTimeoutException) {
                            mutableConnected.value = false
                        }
                    }
                }
            } catch (_: Exception) {
                if (isActive) mutableConnected.value = false
            } finally {
                socket = null
            }
        }
    }

    fun stop() {
        socket?.close()
        job?.cancel()
        scope?.cancel()
        job = null
        scope = null
        mutableConnected.value = false
    }
}
