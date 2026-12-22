package cc.yevqo.flightdeck
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

class MainActivity : ComponentActivity() {
    private lateinit var client: TelemetryClient
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        client = TelemetryClient()
        client.start()
        setContent {
            val data by client.telemetry.collectAsState()
            val connected by client.connected.collectAsState()
            CockpitHome(data, connected)
        }
    }
    override fun onDestroy() { client.stop(); super.onDestroy() }
}

@Composable private fun CockpitHome(data: FlightTelemetry, connected: Boolean) {
    MaterialTheme(colorScheme = darkColorScheme()) {
        Row(Modifier.fillMaxSize().background(Color(0xFF090D16)).padding(12.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            Column(Modifier.weight(1.2f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("FLIGHTDECK", color = Color(0xFFE9EEF8), fontSize = 23.sp)
                    Spacer(Modifier.width(12.dp))
                    Text(if (connected) "LIVE" else "NO DATA", color = if (connected) Color(0xFF7DD3A7) else Color(0xFFFFC66D), fontSize = 11.sp)
                }
                Panel("PRIMARY FLIGHT DISPLAY", Modifier.weight(1f)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
                        Readout("IAS", data.iasKt.display(0), "KT")
                        Readout("ALT", data.altitudeFt.display(0), "FT")
                        Readout("HDG", data.headingDeg.display(0), "DEG")
                    }
                    Text("PITCH  ${data.pitchDeg.display(1)}°   ROLL  ${data.rollDeg.display(1)}°   VSI  ${data.verticalSpeedFpm.display(0)} FPM", color = Color(0xFF9AA8BD), fontSize = 11.sp)
                }
            }
            Column(Modifier.weight(1f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Panel("AUTOPILOT", Modifier.weight(1f)) {
                    Text("HDG     ALT     VS     NAV     APP", color = Color(0xFF8AB4FF))
                    Text("Controls locked until aircraft mapping is verified.", color = Color(0xFF9AA8BD), fontSize = 12.sp)
                }
                Panel("RADIOS / VATSIM", Modifier.weight(1f)) {
                    Text("COM1  ---.---", color = Color.White, fontSize = 18.sp)
                    Text("COM2  ---.---", color = Color.White, fontSize = 18.sp)
                    Text("Radio mapping not configured", color = Color(0xFF9AA8BD), fontSize = 12.sp)
                }
            }
            Column(Modifier.weight(.8f).fillMaxHeight(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Panel("AIRCRAFT PROFILE", Modifier.weight(1f)) {
                    Text("Generic X-Plane", color = Color.White)
                    Text("Zibo 737 · A320 · Embraer adapters pending", color = Color(0xFF9AA8BD), fontSize = 12.sp)
                }
                Panel("CONNECTION", Modifier.weight(1f)) {
                    Text("UDP :49050", color = Color.White)
                    Text(if (connected) "Telemetry received" else "Waiting for Windows Bridge", color = if (connected) Color(0xFF7DD3A7) else Color(0xFFFFC66D), fontSize = 12.sp)
                }
            }
        }
    }
}
private fun Double?.display(digits: Int): String = this?.let { String.format(java.util.Locale.US, "%." + digits + "f", it) } ?: "---"
@Composable private fun Panel(title: String, modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Column(modifier.background(Color(0xFF111827), RoundedCornerShape(14.dp)).padding(14.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(title, color = Color(0xFF8AB4FF), fontSize = 12.sp); content()
    }
}
@Composable private fun Readout(label: String, value: String, unit: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(label, color = Color(0xFF9AA8BD), fontSize = 12.sp)
        Text(value, color = Color(0xFFE9EEF8), fontSize = 28.sp)
        Text(unit, color = Color(0xFF9AA8BD), fontSize = 10.sp)
    }
}