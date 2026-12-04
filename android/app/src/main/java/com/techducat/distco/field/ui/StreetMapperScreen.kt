package com.techducat.distco.field.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.techducat.distco.field.data.Api
import com.techducat.distco.field.data.ApiException
import com.techducat.distco.field.util.Photos
import com.techducat.distco.field.util.RequireLocation
import com.techducat.distco.field.util.rememberLocation
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File

private const val MAX_POINTS = 100_000
private const val MAX_SPEED_MS = 25.0 / 6.0     // ~15 km/h: faster than this is not walking the street

private val POLE_RX = Regex("[a-zA-Z]{2}[0-9]-[0-9]{4}")
private val TRAFO_RX = Regex("[a-zA-Z][0-9]{6}")

@Composable
fun StreetMapperScreen(onBack: () -> Unit) {
    AppScaffold("Street mapper", onBack = onBack) { pad ->
        Box(Modifier.padding(pad)) {
            RequireLocation {
                Loader(Unit, { Api.getObject("/agent/street/schedule") }) { d, reload ->
                    val items = d.getJSONArray("items")
                    if (items.length() == 0) {
                        ScreenColumn(PaddingValues(0.dp)) {
                            Text("No streets are waiting for you today.")
                            Button(onClick = reload) { Text("Check again") }
                        }
                    } else {
                        val first = items.getJSONObject(0)
                        key(first.getLong("id")) { Mapper(first, items.length(), reload) }
                    }
                }
            }
        }
    }
}

@Composable
private fun Mapper(street: JSONObject, remaining: Int, onDone: () -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    val itemId = street.getLong("id")

    var stage by rememberSaveable { mutableStateOf("idle") }   // idle | recording | finish
    val points = remember { StringBuilder() }
    var pointCount by remember { mutableIntStateOf(0) }
    var distance by remember { mutableStateOf(0.0) }
    var prev by remember { mutableStateOf<android.location.Location?>(null) }
    var warn by remember { mutableStateOf<String?>(null) }
    var err by remember { mutableStateOf<String?>(null) }
    var busy by remember { mutableStateOf(false) }
    var skipDialog by remember { mutableStateOf(false) }

    var maxRange by rememberSaveable { mutableStateOf("") }
    var firstPole by rememberSaveable { mutableStateOf("") }
    var lastPole by rememberSaveable { mutableStateOf("") }
    var firstTrafo by rememberSaveable { mutableStateOf("") }
    var lastTrafo by rememberSaveable { mutableStateOf("") }
    val photoLabels = listOf("Street begin", "First transformer", "First pole", "Last transformer", "Last pole", "Street end")
    val photos = rememberSaveable { mutableStateOf(List<String?>(6) { null }.let { ArrayList(it) }) }

    fun reset() {
        points.setLength(0); pointCount = 0; distance = 0.0; prev = null
    }

    val loc by rememberLocation(minDistanceMeters = 0.5f, onFix = { l ->
        if (stage == "recording" && pointCount < MAX_POINTS) {
            if (l.hasSpeed() && l.speed > MAX_SPEED_MS) {
                stage = "idle"; reset()
                warn = "You are moving too fast. Recording was cancelled — walk the street and start again."
            } else {
                prev?.let { distance += l.distanceTo(it) }
                prev = l
                if (points.isNotEmpty()) points.append('_')
                points.append(l.latitude).append(',').append(l.longitude)
                pointCount++
            }
        }
    })

    ScreenColumn(PaddingValues(0.dp)) {
        Text(street.optString("name"), style = MaterialTheme.typography.titleLarge)
        Text("$remaining street(s) left today", style = MaterialTheme.typography.bodySmall)
        Text(
            loc?.let { "GPS: %.6f, %.6f (±%.0f m)".format(it.latitude, it.longitude, it.accuracy) } ?: "Waiting for GPS fix…",
            style = MaterialTheme.typography.bodySmall,
        )
        Banner(warn)

        when (stage) {
            "idle" -> {
                Text("Stand at the beginning of the street, press Start, then walk its full length.")
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(enabled = loc != null, onClick = { reset(); warn = null; stage = "recording" }) { Text("Start") }
                    OutlinedButton(onClick = { skipDialog = true }) { Text("Skip street") }
                }
            }
            "recording" -> {
                Text("Recording…  $pointCount points  ·  %.0f m".format(distance), style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(enabled = pointCount > 1, onClick = { stage = "finish" }) { Text("Stop") }
                    OutlinedButton(onClick = { stage = "idle"; reset() }) { Text("Discard") }
                }
            }
            else -> {
                Text("Recorded $pointCount points, %.0f m".format(distance), style = MaterialTheme.typography.titleMedium)
                Field("Maximum street number", maxRange, { maxRange = it.filter(Char::isDigit) }, keyboard = KeyboardType.Number)
                Field("First pole (e.g. AB1-0001)", firstPole, { firstPole = it.trim() }, supporting = "Format: 2 letters, 1 digit, dash, 4 digits")
                Field("Last pole", lastPole, { lastPole = it.trim() })
                Field("First transformer (e.g. A123456)", firstTrafo, { firstTrafo = it.trim() }, supporting = "Format: 1 letter + 6 digits")
                Field("Last transformer", lastTrafo, { lastTrafo = it.trim() })
                photoLabels.chunked(2).forEachIndexed { r, pair ->
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        pair.forEachIndexed { c, label ->
                            val idx = r * 2 + c
                            PhotoSlot(label, photos.value[idx], { p ->
                                photos.value = ArrayList(photos.value).also { it[idx] = p }
                            }, Modifier.weight(1f))
                        }
                    }
                }
                Banner(err)
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    Button(enabled = !busy, onClick = {
                        err = when {
                            maxRange.isBlank() -> "You must enter a maximum street number to complete this exercise."
                            firstPole.isBlank() -> "You must enter a First Pole."
                            lastPole.isBlank() -> "You must enter a Last Pole."
                            firstTrafo.isBlank() -> "You must enter a First Transformer."
                            lastTrafo.isBlank() -> "You must enter a Last Transformer."
                            !POLE_RX.matches(firstPole) -> "Wrong format for First Pole."
                            !POLE_RX.matches(lastPole) -> "Wrong format for Last Pole."
                            !TRAFO_RX.matches(firstTrafo) -> "Wrong format for First Transformer."
                            !TRAFO_RX.matches(lastTrafo) -> "Wrong format for Last Transformer."
                            firstPole.take(3) != lastPole.take(3) -> "Pole prefixes do not match."
                            firstTrafo.take(1) != lastTrafo.take(1) -> "Transformer prefixes do not match."
                            photos.value.any { it == null } -> "Take all six photos."
                            else -> null
                        }
                        if (err != null) return@Button
                        busy = true
                        scope.launch {
                            try {
                                val files = withContext(Dispatchers.IO) { photos.value.map { Photos.prepareForUpload(ctx, File(it!!)) } }
                                Api.postMultipart(
                                    "/agent/street/$itemId",
                                    mapOf(
                                        "pnts" to points.toString(), "dst" to distance.toString(), "rmax" to maxRange,
                                        "firstPoleId" to firstPole, "lastPoleId" to lastPole,
                                        "firstTransformerId" to firstTrafo, "lastTransformerId" to lastTrafo,
                                        "capturedAt" to System.currentTimeMillis().toString(),
                                    ),
                                    photos = files,
                                )
                                Photos.clear(ctx)
                                onDone()
                            } catch (e: ApiException) {
                                err = e.message
                            } finally { busy = false }
                        }
                    }) { Text(if (busy) "Saving…" else "Save street") }
                    OutlinedButton(enabled = !busy, onClick = { stage = "recording" }) { Text("Resume") }
                }
            }
        }
    }

    if (skipDialog) ReasonDialog("Skip this street", onDismiss = { skipDialog = false }, onConfirm = { reason ->
        skipDialog = false
        scope.launch {
            try {
                Api.postForm("/agent/items/$itemId/skip", mapOf("reason" to reason, "capturedAt" to System.currentTimeMillis().toString()))
                onDone()
            } catch (e: ApiException) { warn = e.message }
        }
    })
}
