package com.techducat.distco.field.ui

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.unit.dp
import com.techducat.distco.field.data.Api
import com.techducat.distco.field.data.ApiException
import com.techducat.distco.field.data.mapObjects
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

/** Computer-based test for agents (replaces distco-web-cbt). */
@Composable
fun CbtScreen(onBack: () -> Unit) {
    AppScaffold("Training test", onBack = onBack) { pad ->
        Loader(Unit, { Api.getObject("/agent/cbt/current") }) { d, _ ->
            ScreenColumn(pad) {
                val testId = d.optLong("testId", -1L)
                if (d.isNull("testId") || d.isNull("question")) {
                    Text("You do not have any running tests for today.")
                } else {
                    TestBody(testId, d.getJSONObject("question"))
                }
            }
        }
    }
}

@Composable
private fun TestBody(testId: Long, first: JSONObject) {
    val scope = rememberCoroutineScope()
    var q by remember { mutableStateOf<JSONObject?>(first) }
    var finished by remember { mutableStateOf(false) }
    var chosen by remember { mutableStateOf(listOf<String>()) }
    var busy by remember { mutableStateOf(false) }
    var err by remember { mutableStateOf<String?>(null) }

    if (finished) {
        Text("You have completed your test for today.", style = MaterialTheme.typography.titleMedium)
        return
    }
    val cur = q ?: return
    key(cur.optLong("id")) {
        Text("Question ${cur.optInt("index") + 1}", style = MaterialTheme.typography.labelLarge)
        Text(cur.optString("text"), style = MaterialTheme.typography.titleMedium)
        val img = remember(cur.optLong("id")) {
            cur.optString("image").takeIf { it.isNotEmpty() && it != "null" }?.let {
                runCatching {
                    val bytes = android.util.Base64.decode(it, android.util.Base64.DEFAULT)
                    BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
                }.getOrNull()
            }
        }
        if (img != null) Image(img, null, Modifier.fillMaxWidth().height(200.dp))
        val opts: JSONArray = cur.getJSONArray("options")
        opts.mapObjects { it.optString("id") to it.optString("text") }.forEach { (id, text) ->
            Row(
                Modifier.fillMaxWidth().clickable { chosen = if (id in chosen) chosen - id else chosen + id },
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Checkbox(id in chosen, { chosen = if (it) chosen + id else chosen - id })
                Text("$id.  $text")
            }
        }
        Banner(err)
        Button(enabled = !busy && chosen.isNotEmpty(), onClick = {
            busy = true; err = null
            scope.launch {
                try {
                    val r = Api.postJson("/agent/cbt/$testId/answer", JSONObject().put("chosen", JSONArray(chosen)))
                    chosen = emptyList()
                    if (r.optBoolean("finished") || r.isNull("question")) finished = true else q = r.getJSONObject("question")
                } catch (e: ApiException) {
                    err = e.message
                } finally { busy = false }
            }
        }) { Text(if (busy) "Submitting…" else "Submit answer") }
    }
}
