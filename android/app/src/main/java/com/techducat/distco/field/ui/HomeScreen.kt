package com.techducat.distco.field.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.techducat.distco.field.data.Api
import com.techducat.distco.field.data.Session
import kotlinx.coroutines.launch

@Composable
private fun Tile(title: String, subtitle: String? = null, onClick: () -> Unit) {
    Card(Modifier.fillMaxWidth().clickable(onClick = onClick)) {
        Column(Modifier.padding(16.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            if (subtitle != null) Text(subtitle, style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
fun HomeScreen(onNavigate: (String) -> Unit) {
    val user = Session.user ?: return
    val scope = rememberCoroutineScope()

    AppScaffold("Distco Field", actions = {
        TextButton(onClick = { onNavigate("settings") }) { Text("Server") }
        TextButton(onClick = { scope.launch { Api.logout() } }) { Text("Sign out") }
    }) { pad ->
        ScreenColumn(pad) {
            Text("Power Distribution Company", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
            Text("Hello, ${user.name}", style = MaterialTheme.typography.headlineSmall)
            Text(
                buildString {
                    append(if (user.isAdmin) "Administrator" else "Field agent")
                    user.districtName?.let { append(" · $it") }
                },
                style = MaterialTheme.typography.bodyMedium,
            )

            if (user.isAdmin) {
                SectionTitle("Administration")
                Tile("Dashboard", "Performance and schedule status charts") { onNavigate("admin/dashboard") }
                Tile("Capture schedules", "View, start, verify and reject") { onNavigate("admin/schedules") }
                Tile("New capture schedule") { onNavigate("admin/create") }
                Tile("Create training test") { onNavigate("admin/cbt") }
                Tile("Import agents / streets") { onNavigate("admin/import") }
            } else {
                // A null captureType means the account may do every kind of capture.
                val ct = user.captureType
                SectionTitle("Today's work")
                Loader(Unit, { Api.getObject("/agent/summary") }) { s, _ ->
                    if (ct == null || ct == "STREET") Tile("Street mapper", "Record a street's GPS path, poles and transformers") { onNavigate("street") }
                    if (ct == null || ct == "ADDRESS") Tile("Address survey", "${s.optInt("address")} pending") { onNavigate("survey/ADDRESS") }
                    if (ct == null || ct == "POLYGON") Tile("Polygon survey", "${s.optInt("polygon")} pending") { onNavigate("survey/POLYGON") }
                    if (ct == null || ct == "CUSTOMER") Tile("Customer survey", "${s.optInt("customer")} pending") { onNavigate("customer") }
                }
                SectionTitle("Tools")
                Tile("Register pole / transformer") { onNavigate("assets") }
                Tile("Training test") { onNavigate("cbt") }
            }
            SectionTitle("Diagnostics")
            Tile("Network check", "Test the connection to the server") { onNavigate("netcheck") }
        }
    }
}
