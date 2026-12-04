package com.techducat.distco.field.ui

import android.location.Location
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.techducat.distco.field.data.Api
import com.techducat.distco.field.data.ApiException
import com.techducat.distco.field.data.long
import com.techducat.distco.field.data.dbl
import com.techducat.distco.field.data.mapObjects
import com.techducat.distco.field.data.str
import com.techducat.distco.field.util.Photos
import com.techducat.distco.field.util.RequireLocation
import com.techducat.distco.field.util.rememberLocation
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File

/** Address and polygon surveys share one screen: they differ only in the header and two extra fields. */
@Composable
fun SurveyScreen(type: String, onBack: () -> Unit) {
    val polygon = type == "POLYGON"
    AppScaffold(if (polygon) "Polygon survey" else "Address survey", onBack = onBack) { pad ->
        Box(Modifier.padding(pad)) {
            RequireLocation {
                Loader(type, { Api.getObject("/agent/next?type=$type") }) { data, reload ->
                    val item = data.optJSONObject("item")
                    if (item == null) {
                        ScreenColumn(PaddingValues(0.dp)) {
                            Text("You have nothing pending for today in this category.")
                            Button(onClick = reload) { Text("Check again") }
                        }
                    } else {
                        key(item.getLong("id")) { SurveyForm(type, item, data.optJSONObject("stats"), reload) }
                    }
                }
            }
        }
    }
}

@Composable
private fun SurveyForm(type: String, item: JSONObject, stats: JSONObject?, onSaved: () -> Unit) {
    val polygon = type == "POLYGON"
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val loc by rememberLocation(minDistanceMeters = 1f)

    var houseNumber by rememberSaveable { mutableStateOf("") }
    var streetId by rememberSaveable { mutableStateOf<String?>(null) }
    var duplicators by rememberSaveable { mutableStateOf("0") }
    var floors by rememberSaveable { mutableStateOf("0") }
    var wings by rememberSaveable { mutableStateOf("0") }
    var stairs by rememberSaveable { mutableStateOf("0") }
    var asymmetric by rememberSaveable { mutableStateOf(false) }
    var photo1 by rememberSaveable { mutableStateOf<String?>(null) }
    var photo2 by rememberSaveable { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    var err by remember { mutableStateOf<String?>(null) }
    var skipDialog by remember { mutableStateOf(false) }
    var streets by remember { mutableStateOf<List<Pair<String, String>>>(emptyList()) }

    // polygon surveys: offer the streets around the current position
    if (polygon) {
        val has = loc != null
        LaunchedEffect(has) {
            val l = loc ?: return@LaunchedEffect
            runCatching {
                streets = Api.getArray("/agent/streets/nearby?lat=${l.latitude}&lon=${l.longitude}")
                    .mapObjects { it.getString("id") to it.getString("name") }
            }
        }
    }

    val listRx = Regex("^(\\d+[,\\s])*\\d+$")
    fun validate(): String? {
        if (polygon && houseNumber.isNotBlank() && houseNumber.toIntOrNull() == null) return "'House number' must be a number."
        if (duplicators.toIntOrNull() == null) return "'Duplicators' must be a number."
        for ((n, v) in listOf("Floors" to floors, "Wings" to wings, "Stairs" to stairs)) {
            if (asymmetric) { if (!listRx.matches(v)) return "'$n' is in the wrong format (e.g. 2,3,3)." }
            else if (v.toIntOrNull() == null) return "'$n' must be a single number (use 'asymmetric' for lists)."
        }
        if (photo1 == null || photo2 == null) return "'Elevation View' and 'Axonometric View' photos are required."
        return null
    }

    ScreenColumn(PaddingValues(0.dp)) {
        Text(item.optString("label"), style = MaterialTheme.typography.titleLarge)
        stats?.let { Stats(it.long("recordCount"), it.dbl("averageCompletion")) }

        if (polygon) {
            val pts = item.optJSONArray("polygon")
            if (pts != null && pts.length() > 2) {
                PolygonPreview((0 until pts.length()).map { pts.getJSONArray(it).let { p -> p.getDouble(0) to p.getDouble(1) } }, loc)
            }
            Field("House number", houseNumber, { houseNumber = it }, keyboard = KeyboardType.Number)
            Dropdown("Street", streets, streetId, { streetId = it }, allowClear = true)
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Text("Asymmetric building")
            Switch(asymmetric, { asymmetric = it })
        }
        Field("Duplicators", duplicators, { duplicators = it }, keyboard = KeyboardType.Number)
        val kb = if (asymmetric) KeyboardType.Text else KeyboardType.Number
        Field("Floors", floors, { floors = it }, keyboard = kb, supporting = if (asymmetric) "Per-wing list, e.g. 2,3,3" else null)
        Field("Wings", wings, { wings = it }, keyboard = kb)
        Field("Stairs", stairs, { stairs = it }, keyboard = kb)

        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            PhotoSlot("Elevation view", photo1, { photo1 = it }, Modifier.weight(1f))
            PhotoSlot("Axonometric view", photo2, { photo2 = it }, Modifier.weight(1f))
        }
        Text(
            loc?.let { "GPS: %.6f, %.6f (±%.0f m)".format(it.latitude, it.longitude, it.accuracy) } ?: "Waiting for GPS fix…",
            style = MaterialTheme.typography.bodySmall,
        )
        Banner(err)
        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            Button(enabled = !busy, onClick = {
                err = validate()
                if (err != null) return@Button
                busy = true
                scope.launch {
                    try {
                        val files = withContext(Dispatchers.IO) { listOf(photo1!!, photo2!!).map { Photos.prepareForUpload(ctx, File(it)) } }
                        val f = mutableMapOf<String, String?>(
                            "floors" to floors.trim(), "wings" to wings.trim(), "stairs" to stairs.trim(),
                            "duplicators" to duplicators.trim(), "asymmetric" to asymmetric.toString(),
                            "latitude" to loc?.latitude?.toString(), "longitude" to loc?.longitude?.toString(),
                            "capturedAt" to System.currentTimeMillis().toString(),
                        )
                        if (polygon) {
                            f["houseNumber"] = houseNumber.trim().ifEmpty { null }
                            f["streetId"] = streetId
                        }
                        Api.postMultipart("/agent/${if (polygon) "polygon" else "address"}/${item.getLong("id")}", f, photos = files)
                        Photos.clear(ctx)
                        onSaved()
                    } catch (e: ApiException) {
                        err = e.message
                    } finally { busy = false }
                }
            }) { Text(if (busy) "Saving…" else "Save & next") }
            OutlinedButton(enabled = !busy, onClick = { skipDialog = true }) { Text("Skip") }
        }
    }

    if (skipDialog) {
        ReasonDialog("Skip this item", onDismiss = { skipDialog = false }, onConfirm = { reason ->
            skipDialog = false
            busy = true
            scope.launch {
                try {
                    Api.postForm("/agent/items/${item.getLong("id")}/skip", mapOf("reason" to reason, "capturedAt" to System.currentTimeMillis().toString()))
                    onSaved()
                } catch (e: ApiException) {
                    err = e.message
                } finally { busy = false }
            }
        })
    }
}

/** Draws the building outline (and the agent's position) so the agent knows which building is meant. */
@Composable
fun PolygonPreview(points: List<Pair<Double, Double>>, me: Location?) {
    val primary = MaterialTheme.colorScheme.primary
    Canvas(Modifier.fillMaxWidth().height(180.dp)) {
        val lats = points.map { it.first } + listOfNotNull(me?.latitude)
        val lons = points.map { it.second } + listOfNotNull(me?.longitude)
        val minLat = lats.min(); val maxLat = lats.max(); val minLon = lons.min(); val maxLon = lons.max()
        val spanLat = (maxLat - minLat).coerceAtLeast(1e-6); val spanLon = (maxLon - minLon).coerceAtLeast(1e-6)
        val pad = 16f
        fun map(lat: Double, lon: Double) = Offset(
            pad + ((lon - minLon) / spanLon).toFloat() * (size.width - 2 * pad),
            pad + (1f - ((lat - minLat) / spanLat).toFloat()) * (size.height - 2 * pad),
        )
        val path = Path()
        points.forEachIndexed { i, p -> val o = map(p.first, p.second); if (i == 0) path.moveTo(o.x, o.y) else path.lineTo(o.x, o.y) }
        path.close()
        drawPath(path, primary.copy(alpha = 0.15f))
        drawPath(path, primary, style = Stroke(width = 4f))
        me?.let { drawCircle(Color(0xFFD32F2F), radius = 10f, center = map(it.latitude, it.longitude)) }
    }
}
