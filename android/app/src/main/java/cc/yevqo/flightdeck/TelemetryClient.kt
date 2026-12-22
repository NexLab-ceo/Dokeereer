package cc.yevqo.flightdeck

import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.net.DatagramPacket
import java.net.DatagramSocket

data class FlightTelemetry(
    val iasKt: Double? = null,
    val altitudeFt: Double? = null,
    val headingDeg: Double? = null,
    val pitchDeg: Double? = null,
    val rollDeg: Double? = null,
    val verticalSpeedFpm: Double? = null
)

class TelemetryClient(private val port: Int = 49050) {
    private val scope = CoroutineScope(Dispatchers.IO)
    private val mutableTelemetry = MutableStateFlow(FlightTelemetry())
    val telemetry: StateFlow<FlightTelemetry> = mutableTelemetry
    private val mutableConnected = MutableStateFlow(false)
    val connected: StateFlow<Boolean> = mutableConnected
    private var job: Job? = null
    private var socket: DatagramSocket? = null

    fun start() {
        if (job?.isActive == true) return
        job = scope.launch {
            try {
                DatagramSocket(port).use { udp ->
                    socket = udp
                    val buffer = ByteArray(8192)
                    while (true) {
                        val packet = DatagramPacket(buffer, buffer.size)
                        udp.receive(packet)
                        val json = JSONObject(String(packet.data, packet.offset, packet.length, Charsets.UTF_8))
                        if (json.optInt("v") != 1 || json.optString("type") != "telemetry") continue
                        val data = json.optJSONObject("data") ?: continue
                        mutableTelemetry.value = FlightTelemetry(
                            iasKt = data.optNullableDouble("ias_kt"),
                            altitudeFt = data.optNullableDouble("altitude_ft"),
                            headingDeg = data.optNullableDouble("heading_deg"),
                            pitchDeg = data.optNullableDouble("pitch_deg"),
                            rollDeg = data.optNullableDouble("roll_deg"),
                            verticalSpeedFpm = data.optNullableDouble("vertical_speed_fpm")
                        )
                        mutableConnected.value = true
                    }
                }
            } catch (_: Exception) {
                mutableConnected.value = false
            }
        }
    }

    fun stop() {
        socket?.close()
        job?.cancel()
        scope.cancel()
        mutableConnected.value = false
    }
}

private fun JSONObject.optNullableDouble(key: String): Double? =
    if (!has(key) || isNull(key)) null else optDouble(key)
