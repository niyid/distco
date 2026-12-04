package com.techducat.distco.field.ui

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.matchParentSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.techducat.distco.field.data.ApiException
import com.techducat.distco.field.util.Photos
import kotlinx.coroutines.CancellationException

@Composable
fun DistcoTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(primary = Color(0xFF0B5FA5), secondary = Color(0xFF2E7D32)),
        content = content,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppScaffold(
    title: String,
    onBack: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
    content: @Composable (PaddingValues) -> Unit,
) {
    Scaffold(topBar = {
        TopAppBar(
            title = { Text(title) },
            navigationIcon = {
                if (onBack != null) IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back") }
            },
            actions = actions,
        )
    }, content = content)
}

/** Scrollable padded column used by every form screen. */
@Composable
fun ScreenColumn(pad: PaddingValues, content: @Composable () -> Unit) {
    Column(
        Modifier.fillMaxSize().padding(pad).verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) { content() }
}

@Composable
fun Banner(msg: String?, error: Boolean = true) {
    if (!msg.isNullOrBlank()) {
        Text(msg, color = if (error) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.secondary)
    }
}

@Composable
fun SectionTitle(t: String) = Text(t, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)

@Composable
fun Busy(modifier: Modifier = Modifier.fillMaxSize()) =
    Box(modifier, contentAlignment = Alignment.Center) { CircularProgressIndicator() }

sealed interface Load<out T> {
    data object Busy : Load<Nothing>
    data class Ok<T>(val value: T) : Load<T>
    data class Err(val message: String) : Load<Nothing>
}

/** Runs [load] when [key] changes (or on retry/reload) and renders loading / error / content. */
@Composable
fun <T> Loader(key: Any?, load: suspend () -> T, content: @Composable (T, () -> Unit) -> Unit) {
    var version by remember { mutableIntStateOf(0) }
    var state by remember(key, version) { mutableStateOf<Load<T>>(Load.Busy) }
    LaunchedEffect(key, version) {
        state = Load.Busy
        state = try {
            Load.Ok(load())
        } catch (e: CancellationException) {
            throw e
        } catch (e: ApiException) {
            Load.Err(e.message ?: "Error")
        } catch (e: Exception) {
            Load.Err(e.message ?: "Unexpected error")
        }
    }
    when (val s = state) {
        is Load.Busy -> Busy()
        is Load.Err -> Column(
            Modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Banner(s.message)
            Button(onClick = { version++ }) { Text("Retry") }
        }
        is Load.Ok -> content(s.value) { version++ }
    }
}

@Composable
fun Field(
    label: String,
    value: String,
    onChange: (String) -> Unit,
    modifier: Modifier = Modifier.fillMaxWidth(),
    keyboard: KeyboardType = KeyboardType.Text,
    singleLine: Boolean = true,
    error: Boolean = false,
    supporting: String? = null,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onChange,
        label = { Text(label) },
        modifier = modifier,
        singleLine = singleLine,
        isError = error,
        supportingText = supporting?.let { { Text(it) } },
        keyboardOptions = KeyboardOptions(keyboardType = keyboard),
    )
}

/** Simple dropdown: options are (value, label) pairs. */
@Composable
fun Dropdown(
    label: String,
    options: List<Pair<String, String>>,
    selected: String?,
    onSelect: (String?) -> Unit,
    allowClear: Boolean = false,
    modifier: Modifier = Modifier.fillMaxWidth(),
) {
    var expanded by remember { mutableStateOf(false) }
    Box(modifier) {
        OutlinedTextField(
            value = options.firstOrNull { it.first == selected }?.second ?: "",
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { Icon(Icons.Filled.ArrowDropDown, null) },
            modifier = Modifier.fillMaxWidth(),
        )
        Box(Modifier.matchParentSize().clickable { expanded = true })
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            if (allowClear) DropdownMenuItem(text = { Text("—") }, onClick = { onSelect(null); expanded = false })
            options.forEach { (v, l) ->
                DropdownMenuItem(text = { Text(l) }, onClick = { onSelect(v); expanded = false })
            }
        }
    }
}

@Composable
fun YesNo(label: String, value: Boolean?, onChange: (Boolean?) -> Unit) {
    Column {
        Text(label, style = MaterialTheme.typography.bodyMedium)
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf(true to "Yes", false to "No").forEach { (v, l) ->
                val on = value == v
                if (on) Button(onClick = { onChange(null) }) { Text(l) }
                else TextButton(onClick = { onChange(v) }) { Text(l) }
            }
        }
    }
}

/** Tap to take a photo with the system camera; shows a thumbnail. [path] is the file path of the captured image. */
@Composable
fun PhotoSlot(label: String, path: String?, onPath: (String?) -> Unit, modifier: Modifier = Modifier) {
    val ctx = LocalContext.current
    var pending by rememberSaveable { mutableStateOf<String?>(null) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicture()) { ok ->
        val p = pending
        if (ok && p != null) onPath(p) else p?.let { java.io.File(it).delete() }
        pending = null
    }
    val bmp = remember(path) { path?.let { runCatching { Photos.thumbnail(it)?.asImageBitmap() }.getOrNull() } }
    Card(modifier.clickable {
        val f = Photos.newFile(ctx)
        pending = f.path
        launcher.launch(Photos.uriFor(ctx, f))
    }) {
        Column(Modifier.fillMaxWidth().padding(8.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            if (bmp != null) Image(bmp, label, Modifier.fillMaxWidth().height(110.dp), contentScale = ContentScale.Crop)
            else Box(Modifier.fillMaxWidth().height(110.dp), contentAlignment = Alignment.Center) { Text("📷", style = MaterialTheme.typography.headlineMedium) }
            Text(label + if (path != null) " ✓" else "", style = MaterialTheme.typography.labelLarge)
        }
    }
}

@Composable
fun ReasonDialog(title: String, onConfirm: (String) -> Unit, onDismiss: () -> Unit) {
    var reason by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Field("Reason", reason, { reason = it }) },
        confirmButton = { TextButton(enabled = reason.isNotBlank(), onClick = { onConfirm(reason.trim()) }) { Text("Confirm") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } },
    )
}

@Composable
fun Stats(recordCount: Long?, avg: Double?) {
    if (recordCount != null) {
        Text(
            "Done so far: $recordCount" + (avg?.let { "  ·  avg ${"%.1f".format(it)} min each" } ?: ""),
            style = MaterialTheme.typography.bodySmall,
        )
    }
}
