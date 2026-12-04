package com.techducat.distco.field.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.techducat.distco.field.data.Api
import com.techducat.distco.field.data.ApiException
import com.techducat.distco.field.data.mapObjects
import com.techducat.distco.field.util.RequireLocation
import com.techducat.distco.field.util.rememberLocation
import kotlinx.coroutines.launch
import org.json.JSONObject

@Composable
fun PoleTransformerScreen(onBack: () -> Unit) {
    AppScaffold("Register pole / transformer", onBack = onBack) { pad ->
        RequireLocation { Body(pad) }
    }
}

@Composable
private fun Body(pad: androidx.compose.foundation.layout.PaddingValues) {
    val scope = rememberCoroutineScope()
    val loc by rememberLocation()
    var pole by rememberSaveable { mutableStateOf(true) }
    var id by rememberSaveable { mutableStateOf("") }
    var feeder by rememberSaveable { mutableStateOf(false) }
    var desc by rememberSaveable { mutableStateOf("") }
    var streetId by rememberSaveable { mutableStateOf<String?>(null) }
    var streets by remember { mutableStateOf<List<Pair<String, String>>>(emptyList()) }
    var msg by remember { mutableStateOf<String?>(null) }
    var ok by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }

    val has = loc != null
    LaunchedEffect(has) {
        val l = loc ?: return@LaunchedEffect
        runCatching {
            streets = Api.getArray("/agent/streets/nearby?lat=${l.latitude}&lon=${l.longitude}").mapObjects { it.getString("id") to it.getString("name") }
        }
    }

    ScreenColumn(pad) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (pole) Button(onClick = {}) { Text("Pole") } else TextButton(onClick = { pole = true; msg = null }) { Text("Pole") }
            if (!pole) Button(onClick = {}) { Text("Transformer") } else TextButton(onClick = { pole = false; msg = null }) { Text("Transformer") }
        }
        Field(if (pole) "Pole number (e.g. AB1-0001)" else "Transformer number", id, { id = it.trim() })
        if (pole) Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Feeder pole"); Switch(feeder, { feeder = it })
        }
        Dropdown("Street", streets, streetId, { streetId = it }, allowClear = true)
        Field("Description / location", desc, { desc = it })
        Text(
            loc?.let { "GPS: %.6f, %.6f (±%.0f m)".format(it.latitude, it.longitude, it.accuracy) } ?: "Waiting for GPS fix…",
            style = MaterialTheme.typography.bodySmall,
        )
        Banner(msg, error = !ok)
        Button(enabled = !busy && loc != null && id.isNotBlank(), modifier = Modifier.fillMaxWidth(), onClick = {
            busy = true; msg = null
            scope.launch {
                try {
                    val b = JSONObject().put("latitude", loc!!.latitude).put("longitude", loc!!.longitude).put("description", desc)
                    streetId?.let { b.put("streetId", it) }
                    if (pole) Api.postJson("/agent/poles", b.put("poleId", id).put("feeder", feeder))
                    else Api.postJson("/agent/transformers", b.put("transformerId", id))
                    ok = true; msg = "Saved."; id = ""; desc = ""
                } catch (e: ApiException) {
                    ok = false; msg = e.message
                } finally { busy = false }
            }
        }) { Text(if (busy) "Saving…" else "Save") }
    }
}
