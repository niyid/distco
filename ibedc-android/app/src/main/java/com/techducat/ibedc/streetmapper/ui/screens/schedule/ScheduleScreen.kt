package com.techducat.ibedc.streetmapper.ui.screens.schedule

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.techducat.ibedc.streetmapper.data.model.StreetScheduleItem

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScheduleScreen(
    agentId: Long,
    onItemSelected: (StreetScheduleItem) -> Unit,
    viewModel: ScheduleViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(agentId) {
        viewModel.loadSchedule(agentId)
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Today's Schedule") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                ),
                actions = {
                    // Offline indicator (replaces NetworkStatus text view in legacy layout)
                    Icon(
                        imageVector = if (uiState.isOnline) Icons.Default.Wifi else Icons.Default.WifiOff,
                        contentDescription = if (uiState.isOnline) "Online" else "Offline",
                        tint = if (uiState.isOnline)
                            MaterialTheme.colorScheme.primary
                        else
                            MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(end = 16.dp)
                    )
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when {
                uiState.isLoading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }

                uiState.items.isEmpty() && !uiState.isLoading -> {
                    EmptyScheduleMessage(
                        modifier = Modifier.align(Alignment.Center),
                        isOnline = uiState.isOnline
                    )
                }

                else -> {
                    Column {
                        // ── Sync banner ───────────────────────────────────────
                        AnimatedVisibility(visible = uiState.syncedCount > 0) {
                            Card(
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.tertiaryContainer
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(8.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(Icons.Default.CloudDone, contentDescription = null)
                                    Spacer(Modifier.width(8.dp))
                                    Text("${uiState.syncedCount} offline capture(s) synced")
                                }
                            }
                        }

                        // ── Item list ─────────────────────────────────────────
                        LazyColumn(
                            contentPadding = PaddingValues(8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            items(
                                items = uiState.items,
                                key = { it.itemId }
                            ) { item ->
                                ScheduleItemCard(
                                    item = item,
                                    onClick = { onItemSelected(item) }
                                )
                            }
                        }
                    }
                }
            }

            // Error
            uiState.error?.let { err ->
                Snackbar(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(8.dp),
                    action = {
                        TextButton(onClick = viewModel::clearError) { Text("Dismiss") }
                    }
                ) { Text(err) }
            }
        }
    }
}

@Composable
private fun ScheduleItemCard(
    item: StreetScheduleItem,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Default.Map,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(40.dp)
            )
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.streetDescription,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = item.communityDescription,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            // Status chip
            item.status?.let { status ->
                FilterChip(
                    selected = false,
                    onClick = {},
                    label = { Text(status, style = MaterialTheme.typography.labelSmall) }
                )
            }
        }
    }
}

@Composable
private fun EmptyScheduleMessage(
    modifier: Modifier = Modifier,
    isOnline: Boolean
) {
    Column(
        modifier = modifier.padding(32.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Default.EventBusy,
            contentDescription = null,
            modifier = Modifier.size(64.dp),
            tint = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text = if (isOnline) "No schedule assigned for today"
                   else "Offline – connect to load schedule",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
