package com.techducat.distco.field.ui

import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import com.techducat.distco.field.data.Api
import com.techducat.distco.field.data.ApiException
import com.techducat.distco.field.data.Session
import com.techducat.distco.field.util.rememberLocation
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

/** Replaces the old distco-network-latency app: measures round-trip time to the configured server (HTTP, not ICMP). */
@Composable
fun NetworkCheckScreen(onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    val loc by rememberLocation()
    var running by remember { mutableStateOf(false) }
    var progress by remember { mutableStateOf(0) }
    var result by remember { mutableStateOf<String?>(null) }
    val samples = 20

    AppScaffold("Network check", onBack = onBack) { pad ->
        ScreenColumn(pad) {
            Text("Server: ${Session.baseUrl}")
            Text(loc?.let { "Location: %.6f, %.6f".format(it.latitude, it.longitude) } ?: "Location: unavailable", style = MaterialTheme.typography.bodySmall)
            Button(enabled = !running, onClick = {
                running = true; result = null; progress = 0
                scope.launch {
                    val times = mutableListOf<Long>()
                    var lost = 0
                    var lastErr: String? = null
                    repeat(samples) {
                        try { times += Api.ping(Session.baseUrl) } catch (e: ApiException) { lost++; lastErr = e.message }
                        progress = it + 1
                        delay(200)
                    }
                    result = if (times.isEmpty()) "All $samples requests failed.\n${lastErr ?: ""}"
                    else "Sent: $samples   Received: ${times.size}   Lost: $lost (${lost * 100 / samples}%)\n" +
                        "Round trip  min ${times.min()} ms / avg ${times.average().toLong()} ms / max ${times.max()} ms"
                    running = false
                }
            }) { Text(if (running) "Testing… $progress/$samples" else "Run test") }
            result?.let { Text(it) }
        }
    }
}
