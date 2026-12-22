package cc.yevqo.flightdeck
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.json.JSONObject
import java.net.DatagramPacket
import java.net.DatagramSocket

data class FlightTelemetry(val iasKt: Double? = null, val altitudeFt: Double? = null, val headingDeg: Double? = null, val pitchDeg: Double? = null, val rollDeg: Double? = null, val verticalSpeedFpm: Double? = null)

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
        val s = CoroutineScope(SupervisorJob() + Dispatchers.IO); scope = s
        job = s.launch {
            try {
                DatagramSocket(port).use { udp ->
                    socket = udp
                    val buffer = ByteArray(8192)
                    while (isActive) {
                        val packet = DatagramPacket(buffer, buffer.size); udp.receive(packet)
                        val json = JSONObject(String(packet.data, packet.offset, packet.length, Charsets.UTF_8))
                        if (json.optInt("v") != 1 || json.optString("type") != "telemetry") continue
                        val d = json.optJSONObject("data") ?: continue
                        mutableTelemetry.value = FlightTelemetry(d.number("ias_kt"), d.number("altitude_ft"), d.number("heading_deg"), d.number("pitch_deg"), d.number("roll_deg"), d.number("vertical_speed_fpm"))
                        mutableConnected.value = true
                    }
                }
            } catch (_: Exception) { if (isActive) mutableConnected.value = false }
            finally { socket = null }
        }
    }
    fun stop() { socket?.close(); job?.cancel(); scope?.cancel(); job = null; scope = null; mutableConnected.value = false }
}
private fun JSONObject.number(k: String): Double? = if (!has(k) || isNull(k)) null else optDouble(k).takeIf { it.isFinite() }