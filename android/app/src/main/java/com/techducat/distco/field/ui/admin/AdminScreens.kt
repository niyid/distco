package com.techducat.distco.field.ui.admin

import android.graphics.BitmapFactory
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.techducat.distco.field.data.Api
import com.techducat.distco.field.data.ApiException
import com.techducat.distco.field.data.long
import com.techducat.distco.field.data.mapObjects
import com.techducat.distco.field.data.str
import com.techducat.distco.field.ui.AppScaffold
import com.techducat.distco.field.ui.Banner
import com.techducat.distco.field.ui.Busy
import com.techducat.distco.field.ui.Dropdown
import com.techducat.distco.field.ui.Field
import com.techducat.distco.field.ui.Loader
import com.techducat.distco.field.ui.ScreenColumn
import com.techducat.distco.field.ui.SectionTitle
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private val STATUS_COLORS = mapOf(
    "COMPLETED" to Color(0xFF2E7D32), "VERIFIED" to Color(0xFF00695C), "SKIPPED" to Color(0xFFEF6C00),
    "REJECTED" to Color(0xFFC62828), "INVALID" to Color(0xFF757575), "PENDING" to Color(0xFF1565C0),
)

private fun fmt(ms: Long?) = ms?.let { SimpleDateFormat("d MMM yyyy", Locale.getDefault()).format(Date(it)) } ?: "—"

// ------------------------------------------------------------------------------------------------ dashboard

@Composable
fun AdminDashboardScreen(onBack: () -> Unit) {
    var type by rememberSaveable { mutableStateOf("ADDRESS") }
    AppScaffold("Dashboard", onBack = onBack) { pad ->
        ScreenColumn(pad) {
            DistrictBar { district ->
                Dropdown("Capture type", CAPTURE_TYPES, type, { type = it ?: "ADDRESS" })
                Loader(district + type, {
                    Pair(Api.getObject("/admin/charts/status?districtId=${enc(district)}&type=$type"), Api.getArray("/admin/charts/performance?districtId=${enc(district)}&type=$type"))
                }) { (status, perf), _ ->
                    SectionTitle("Schedule items by status")
                    val keys = status.keys().asSequence().toList()
                    val max = keys.maxOfOrNull { status.optLong(it) }?.coerceAtLeast(1L) ?: 1L
                    keys.forEach { k ->
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(k.lowercase().replaceFirstChar { it.uppercase() }, Modifier.width(96.dp), style = MaterialTheme.typography.bodySmall)
                            Box(Modifier.weight(1f)) {
                                Box(Modifier.fillMaxWidth((status.optLong(k).toFloat() / max).coerceIn(0.01f, 1f)).height(18.dp).background(STATUS_COLORS[k] ?: Color.Gray))
                            }
                            Text(status.optLong(k).toString(), style = MaterialTheme.typography.bodySmall)
                        }
                    }
                    SectionTitle("Completion performance")
                    LineChart(perf)
                }
            }
        }
    }
}

private fun enc(s: String) = java.net.URLEncoder.encode(s, "UTF-8")

@Composable
private fun LineChart(data: JSONArray) {
    if (data.length() < 2) { Text("Not enough data yet."); return }
    val line = MaterialTheme.colorScheme.primary
    val ys = (0 until data.length()).map { data.getJSONObject(it).optDouble("y") }
    Canvas(Modifier.fillMaxWidth().height(200.dp)) {
        val maxY = ys.max().coerceAtLeast(1e-6); val minY = ys.min().coerceAtMost(0.0)
        val pad = 12f
        val path = Path()
        ys.forEachIndexed { i, y ->
            val x = pad + i.toFloat() / (ys.size - 1) * (size.width - 2 * pad)
            val py = pad + (1f - ((y - minY) / (maxY - minY)).toFloat()) * (size.height - 2 * pad)
            if (i == 0) path.moveTo(x, py) else path.lineTo(x, py)
        }
        drawPath(path, line, style = Stroke(width = 5f))
        drawLine(Color.Gray, Offset(pad, size.height - pad), Offset(size.width - pad, size.height - pad))
    }
}

// ------------------------------------------------------------------------------------------------ schedules

@Composable
fun ScheduleListScreen(onBack: () -> Unit, onOpen: (Long) -> Unit) {
    var type by rememberSaveable { mutableStateOf<String?>(null) }
    var date by rememberSaveable { mutableStateOf("") }
    AppScaffold("Capture schedules", onBack = onBack) { pad ->
        ScreenColumn(pad) {
            DistrictBar { district ->
                Dropdown("Capture type", CAPTURE_TYPES, type, { type = it }, allowClear = true)
                Field("Start date (yyyy-MM-dd, optional)", date, { date = it })
                Loader(listOf(district, type, date), {
                    val q = "/admin/schedules?districtId=${enc(district)}" + (type?.let { "&type=$it" } ?: "") + (date.takeIf { it.length == 10 }?.let { "&date=$it" } ?: "")
                    Api.getArray(q)
                }) { list, _ ->
                    if (list.length() == 0) Text("No schedules found.")
                    list.mapObjects { it }.forEach { s ->
                        Card(Modifier.fillMaxWidth().clickable { onOpen(s.getLong("id")) }) {
                            Column(Modifier.padding(12.dp)) {
                                Text(s.optString("description"), style = MaterialTheme.typography.titleSmall)
                                Text("${s.optString("type")} · starts ${fmt(s.long("startDate"))} · ${s.optInt("itemCount")} items", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ScheduleDetailScreen(id: Long, onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    var status by rememberSaveable { mutableStateOf<String?>(null) }
    var version by remember { mutableStateOf(0) }
    var msg by remember { mutableStateOf<String?>(null) }
    var photoIds by remember { mutableStateOf<List<Long>?>(null) }

    AppScaffold("Schedule #$id", onBack = onBack) { pad ->
        ScreenColumn(pad) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = { scope.launch { try { Api.postJson("/admin/schedules/$id/start"); msg = "Schedule started." } catch (e: ApiException) { msg = e.message } } }) { Text("Start") }
                OutlinedButton(onClick = {
                    scope.launch { try { Api.postJson("/admin/schedules/$id/verify-all"); msg = "All completed items verified."; version++ } catch (e: ApiException) { msg = e.message } }
                }) { Text("Verify all") }
            }
            Banner(msg, error = false)
            Dropdown("Show", listOf("PENDING", "COMPLETED", "VERIFIED", "SKIPPED", "REJECTED", "INVALID").map { it to it.lowercase().replaceFirstChar { c -> c.uppercase() } }, status, { status = it }, allowClear = true)
            Loader(listOf(id, status, version), { Api.getArray("/admin/schedules/$id/items" + (status?.let { "?status=$it" } ?: "")) }) { items, _ ->
                if (items.length() == 0) Text("No items.")
                items.mapObjects { it }.forEach { it ->
                    val st = it.optString("status")
                    val photos = it.optJSONArray("photoIds") ?: JSONArray()
                    Card(Modifier.fillMaxWidth()) {
                        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(it.str("label") ?: "Item ${it.getLong("id")}", style = MaterialTheme.typography.titleSmall)
                            Text(st, color = STATUS_COLORS[st] ?: Color.Gray, style = MaterialTheme.typography.labelLarge)
                            it.str("agent")?.let { a -> Text("Agent: $a", style = MaterialTheme.typography.bodySmall) }
                            it.str("skippedReason")?.let { r -> Text("Skipped: $r", style = MaterialTheme.typography.bodySmall) }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                if (photos.length() > 0) TextButton(onClick = { photoIds = (0 until photos.length()).map { i -> photos.getLong(i) } }) { Text("Photos (${photos.length()})") }
                                if (st == "COMPLETED") {
                                    TextButton(onClick = { scope.launch { try { Api.postJson("/admin/items/${it.getLong("id")}/verify"); version++ } catch (e: ApiException) { msg = e.message } } }) { Text("Verify") }
                                    TextButton(onClick = { scope.launch { try { Api.postJson("/admin/items/${it.getLong("id")}/reject"); version++ } catch (e: ApiException) { msg = e.message } } }) { Text("Reject") }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
    photoIds?.let { PhotoViewer(it) { photoIds = null } }
}

@Composable
private fun PhotoViewer(ids: List<Long>, onDismiss: () -> Unit) {
    var index by remember { mutableStateOf(0) }
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = { TextButton(onClick = onDismiss) { Text("Close") } },
        dismissButton = { if (ids.size > 1) TextButton(onClick = { index = (index + 1) % ids.size }) { Text("Next (${index + 1}/${ids.size})") } },
        text = {
            Loader(ids[index], {
                val b = Api.getBytes("/admin/photos/${ids[index]}")
                BitmapFactory.decodeByteArray(b, 0, b.size)?.asImageBitmap()
            }) { bmp, _ ->
                if (bmp != null) Image(bmp, null, Modifier.fillMaxWidth()) else Text("Cannot display this photo.")
            }
        },
    )
}

// ------------------------------------------------------------------------------------------------ create schedule / test

private fun JSONArray.idNames() = mapObjects { it.getLong("id") to it.optString("name") }

@Composable
fun CreateScheduleScreen(onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    var type by rememberSaveable { mutableStateOf("ADDRESS") }
    var addSkipped by rememberSaveable { mutableStateOf(false) }
    var desc by rememberSaveable { mutableStateOf("") }
    var date by rememberSaveable { mutableStateOf(today()) }
    var agents by remember { mutableStateOf(setOf<Long>()) }
    var sups by remember { mutableStateOf(setOf<Long>()) }
    var msg by remember { mutableStateOf<String?>(null) }
    var ok by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }

    AppScaffold("New capture schedule", onBack = onBack) { pad ->
        ScreenColumn(pad) {
            DistrictBar { district ->
                Dropdown("Capture type", CAPTURE_TYPES, type, { type = it ?: "ADDRESS" })
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) { Text("Include previously skipped"); Switch(addSkipped, { addSkipped = it }) }
                OutlinedButton(enabled = !busy, onClick = {
                    scope.launch {
                        try {
                            val r = Api.postJson("/admin/schedules/preview", JSONObject().put("type", type).put("districtId", district).put("addSkipped", addSkipped))
                            ok = true; msg = "Available targets: ${r.optLong("available")}"
                        } catch (e: ApiException) { ok = false; msg = e.message }
                    }
                }) { Text("Check available targets") }
                Field("Description", desc, { desc = it })
                Field("Start date (yyyy-MM-dd)", date, { date = it })

                Loader(listOf(district, type), {
                    Pair(Api.getArray("/admin/agents?districtId=${enc(district)}&type=$type&role=agent").idNames(),
                        Api.getArray("/admin/agents?districtId=${enc(district)}&type=$type&role=supervisor").idNames())
                }) { (a, s), _ ->
                    SectionTitle("Agents"); CheckList(a, agents) { agents = it }
                    SectionTitle("Supervisors"); CheckList(s, sups) { sups = it }
                }
                Banner(msg, error = !ok)
                Button(enabled = !busy, modifier = Modifier.fillMaxWidth(), onClick = {
                    busy = true; msg = null
                    scope.launch {
                        try {
                            val r = Api.postJson("/admin/schedules", JSONObject()
                                .put("type", type).put("districtId", district).put("description", desc).put("startDate", date)
                                .put("agentIds", JSONArray(agents.toList())).put("supervisorIds", JSONArray(sups.toList())).put("addSkipped", addSkipped))
                            ok = r.optBoolean("created")
                            msg = if (ok) "Schedule created with ${r.optInt("itemCount")} items." else "No schedule created: no available targets."
                        } catch (e: ApiException) { ok = false; msg = e.message } finally { busy = false }
                    }
                }) { Text(if (busy) "Creating…" else "Create schedule") }
            }
        }
    }
}

@Composable
fun CreateCbtScreen(onBack: () -> Unit) {
    val scope = rememberCoroutineScope()
    var type by rememberSaveable { mutableStateOf("ADDRESS") }
    var desc by rememberSaveable { mutableStateOf("") }
    var date by rememberSaveable { mutableStateOf(today()) }
    var students by remember { mutableStateOf(setOf<Long>()) }
    var msg by remember { mutableStateOf<String?>(null) }
    var ok by remember { mutableStateOf(false) }

    AppScaffold("Create training test", onBack = onBack) { pad ->
        ScreenColumn(pad) {
            DistrictBar { district ->
                Dropdown("Capture type", CAPTURE_TYPES, type, { type = it ?: "ADDRESS" })
                Field("Description", desc, { desc = it })
                Field("Test date (yyyy-MM-dd)", date, { date = it })
                Loader(listOf(district, type), { Api.getArray("/admin/agents?districtId=${enc(district)}&type=$type&role=agent").idNames() }) { a, _ ->
                    SectionTitle("Agents taking the test"); CheckList(a, students) { students = it }
                }
                Banner(msg, error = !ok)
                Button(enabled = students.isNotEmpty() && desc.isNotBlank(), modifier = Modifier.fillMaxWidth(), onClick = {
                    scope.launch {
                        try {
                            Api.postJson("/admin/cbts", JSONObject().put("type", type).put("description", desc).put("testDate", date).put("studentIds", JSONArray(students.toList())))
                            ok = true; msg = "Test created."
                        } catch (e: ApiException) { ok = false; msg = e.message }
                    }
                }) { Text("Create test") }
            }
        }
    }
}

// ------------------------------------------------------------------------------------------------ import

@Composable
fun ImportScreen(onBack: () -> Unit) {
    val ctx = LocalContext.current
    val scope = rememberCoroutineScope()
    var kind by rememberSaveable { mutableStateOf("0") }
    var community by rememberSaveable { mutableStateOf<String?>(null) }
    var msg by remember { mutableStateOf<String?>(null) }
    var ok by remember { mutableStateOf(false) }
    var busy by remember { mutableStateOf(false) }
    var districtForUpload by remember { mutableStateOf<String?>(null) }

    val picker = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        val district = districtForUpload
        if (uri == null || district == null) return@rememberLauncherForActivityResult
        busy = true; msg = null
        scope.launch {
            try {
                val tmp = kotlinx.coroutines.withContext(kotlinx.coroutines.Dispatchers.IO) {
                    File.createTempFile("import-", ".xls", ctx.cacheDir).also { f ->
                        ctx.contentResolver.openInputStream(uri)?.use { i -> f.outputStream().use { o -> i.copyTo(o) } }
                    }
                }
                val r = Api.postMultipart("/admin/import", mapOf("recordType" to kind, "districtId" to district, "communityId" to community), photos = listOf(tmp), fileField = "file")
                tmp.delete()
                ok = true; msg = "Imported ${r.optLong("imported")} records."
            } catch (e: ApiException) { ok = false; msg = e.message } finally { busy = false }
        }
    }

    AppScaffold("Import data", onBack = onBack) { pad ->
        ScreenColumn(pad) {
            DistrictBar { district ->
                Dropdown("What to import", listOf("0" to "Agents", "1" to "Streets"), kind, { kind = it ?: "0" })
                if (kind == "1") {
                    Loader(district, { Api.getArray("/admin/communities?districtId=${enc(district)}").mapObjects { it.getString("id") to it.optString("name") } }) { cs, _ ->
                        Dropdown("Community", cs, community, { community = it })
                    }
                }
                Text("Choose an Excel (.xls) file with the records.", style = MaterialTheme.typography.bodySmall)
                Banner(msg, error = !ok)
                Button(enabled = !busy && (kind == "0" || community != null), onClick = {
                    districtForUpload = district
                    picker.launch("*/*")
                }) { Text(if (busy) "Uploading…" else "Choose file & import") }
            }
        }
    }
}
