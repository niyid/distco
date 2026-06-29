package com.techducat.ibedc.streetmapper.ui.screens.mapping

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.techducat.ibedc.streetmapper.data.model.StreetScheduleItem

/**
 * Replaces legacy MainActivity.java + main.xml.
 *
 * Start/Stop Recording buttons → MappingViewModel.startRecording() / stopRecording()
 * GPS counter text view        → state.points.size
 * Distance text view           → state.distanceKm
 * Pole/transformer EditTexts   → OutlinedTextField composables
 * Save button                  → MappingViewModel.saveMapping()
 * Skip button + reason dialog  → MappingViewModel.skipItem()
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MappingScreen(
    item: StreetScheduleItem,
    agentId: Long,
    onComplete: () -> Unit,
    viewModel: MappingViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    var showSkipDialog by remember { mutableStateOf(false) }

    // Navigate back when done
    LaunchedEffect(state.saved, state.skipped) {
        if (state.saved || state.skipped) onComplete()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(item.streetDescription, style = MaterialTheme.typography.titleMedium)
                        Text(item.communityDescription,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {

            // ── Status card ────────────────────────────────────────────────
            RecordingStatusCard(state = state)

            // ── Speed warning ──────────────────────────────────────────────
            if (state.speedExceeded) {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Speed, contentDescription = null,
                            tint = MaterialTheme.colorScheme.error)
                        Spacer(Modifier.width(8.dp))
                        Text("Speed limit exceeded – recording stopped",
                            color = MaterialTheme.colorScheme.onErrorContainer)
                    }
                }
            }

            // ── Recording controls ─────────────────────────────────────────
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = viewModel::startRecording,
                    enabled = !state.isRecording && !state.isSaving,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary
                    )
                ) {
                    Icon(Icons.Default.FiberManualRecord, contentDescription = null,
                        modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Start")
                }
                OutlinedButton(
                    onClick = viewModel::stopRecording,
                    enabled = state.isRecording,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Stop, contentDescription = null,
                        modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Stop")
                }
            }

            // ── Max house number ───────────────────────────────────────────
            var houseNumberText by remember { mutableStateOf("") }
            OutlinedTextField(
                value = houseNumberText,
                onValueChange = {
                    houseNumberText = it
                    viewModel.setMaxHouseNumber(it.toIntOrNull())
                },
                label = { Text("Max House Number") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                leadingIcon = { Icon(Icons.Default.Home, contentDescription = null) }
            )

            // ── Pole fields ────────────────────────────────────────────────
            PoleTransformerSection(
                sectionTitle = "Electric Poles",
                firstLabel = "First Pole ID",
                lastLabel = "Last Pole ID",
                onFirstChange = { viewModel.setFirstPole(it, null, null) },
                onLastChange = { viewModel.setLastPole(it, null, null) }
            )

            // ── Transformer fields ─────────────────────────────────────────
            PoleTransformerSection(
                sectionTitle = "Transformers",
                firstLabel = "First Transformer ID",
                lastLabel = "Last Transformer ID",
                onFirstChange = { viewModel.setFirstTransformer(it, null, null) },
                onLastChange = { viewModel.setLastTransformer(it, null, null) }
            )

            Divider()

            // ── Action buttons ─────────────────────────────────────────────
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { viewModel.saveMapping(item.itemId, agentId) },
                    enabled = !state.isRecording && state.points.isNotEmpty() && !state.isSaving,
                    modifier = Modifier.weight(1f)
                ) {
                    if (state.isSaving) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(Icons.Default.CloudUpload, contentDescription = null,
                            modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Save")
                    }
                }
                OutlinedButton(
                    onClick = { showSkipDialog = true },
                    enabled = !state.isSaving,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.SkipNext, contentDescription = null,
                        modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Skip")
                }
            }

            // ── Error message ──────────────────────────────────────────────
            state.error?.let { err ->
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    )
                ) {
                    Text(
                        text = err,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        modifier = Modifier.padding(12.dp)
                    )
                }
            }
        }
    }

    // ── Skip reason dialog ─────────────────────────────────────────────────
    if (showSkipDialog) {
        SkipDialog(
            onDismiss = { showSkipDialog = false },
            onConfirm = { reason ->
                showSkipDialog = false
                viewModel.skipItem(item.itemId, reason)
            }
        )
    }
}

@Composable
private fun RecordingStatusCard(state: MappingUiState) {
    Card(
        colors = CardDefaults.cardColors(
            containerColor = if (state.isRecording)
                MaterialTheme.colorScheme.primaryContainer
            else
                MaterialTheme.colorScheme.surfaceVariant
        ),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            StatusMetric(
                icon = Icons.Default.LocationOn,
                label = "Points",
                value = "${state.points.size}"
            )
            VerticalDivider(Modifier.height(48.dp))
            StatusMetric(
                icon = Icons.Default.Straighten,
                label = "Distance",
                value = "%.2f km".format(state.distanceKm)
            )
            VerticalDivider(Modifier.height(48.dp))
            StatusMetric(
                icon = if (state.isRecording) Icons.Default.FiberManualRecord else Icons.Default.Stop,
                label = "Status",
                value = if (state.isRecording) "Recording" else "Stopped",
                valueColor = if (state.isRecording)
                    MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}

@Composable
private fun StatusMetric(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    value: String,
    valueColor: Color = MaterialTheme.colorScheme.onSurface
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp))
        Text(value, style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold, color = valueColor)
        Text(label, style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun PoleTransformerSection(
    sectionTitle: String,
    firstLabel: String,
    lastLabel: String,
    onFirstChange: (String) -> Unit,
    onLastChange: (String) -> Unit
) {
    var firstValue by remember { mutableStateOf("") }
    var lastValue by remember { mutableStateOf("") }

    Text(sectionTitle, style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary)

    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        OutlinedTextField(
            value = firstValue,
            onValueChange = { firstValue = it; onFirstChange(it) },
            label = { Text(firstLabel) },
            modifier = Modifier.weight(1f),
            singleLine = true
        )
        OutlinedTextField(
            value = lastValue,
            onValueChange = { lastValue = it; onLastChange(it) },
            label = { Text(lastLabel) },
            modifier = Modifier.weight(1f),
            singleLine = true
        )
    }
}

@Composable
private fun SkipDialog(
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var reason by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(Icons.Default.SkipNext, contentDescription = null) },
        title = { Text("Skip Street") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Please provide a reason for skipping this street:")
                OutlinedTextField(
                    value = reason,
                    onValueChange = { reason = it },
                    label = { Text("Reason") },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 3
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(reason) },
                enabled = reason.isNotBlank()
            ) { Text("Skip") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
