package com.techducat.distco.field.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.techducat.distco.field.data.Api
import com.techducat.distco.field.data.ApiException
import com.techducat.distco.field.data.Session
import kotlinx.coroutines.launch

/** Backend address configuration. The only place the server URL is entered. */
@Composable
fun SettingsScreen(onDone: () -> Unit, canGoBack: Boolean, onBack: () -> Unit) {
    var url by rememberSaveable { mutableStateOf(Session.baseUrl) }
    var busy by remember { mutableStateOf(false) }
    var msg by remember { mutableStateOf<String?>(null) }
    var ok by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()

    AppScaffold("Server settings", onBack = if (canGoBack) onBack else null) { pad ->
        ScreenColumn(pad) {
            Text("Enter the address of the DISTCO server this app should talk to.", style = MaterialTheme.typography.bodyMedium)
            OutlinedTextField(
                value = url,
                onValueChange = { url = it; msg = null },
                label = { Text("Server URL") },
                placeholder = { Text("https://example.com/distcow") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Uri),
                supportingText = { Text("Without /api/v1. Examples: http://192.168.43.32:8080/distcow") },
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedButton(enabled = !busy && url.isNotBlank(), onClick = {
                    busy = true; msg = null
                    scope.launch {
                        try {
                            val ms = Api.ping(Session.normalize(url))
                            ok = true; msg = "Connected (${ms} ms)."
                        } catch (e: ApiException) {
                            ok = false; msg = e.message
                        } finally { busy = false }
                    }
                }) { Text("Test connection") }
                Button(enabled = !busy && url.isNotBlank(), onClick = {
                    Session.saveBaseUrl(url)
                    onDone()
                }) { Text("Save") }
            }
            if (busy) CircularProgressIndicator()
            Banner(msg, error = !ok)
            if (Session.token != null) Text("Changing the server signs you out.", style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
fun LoginScreen(onSettings: () -> Unit, onSuccess: () -> Unit) {
    var user by rememberSaveable { mutableStateOf("") }
    var pass by rememberSaveable { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var err by remember { mutableStateOf<String?>(null) }
    val scope = rememberCoroutineScope()

    AppScaffold("Distco Field") { pad ->
        ScreenColumn(pad) {
            Text("Power Distribution Company", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            Text("Sign in", style = MaterialTheme.typography.headlineSmall)
            Field("Username", user, { user = it })
            OutlinedTextField(
                value = pass, onValueChange = { pass = it }, label = { Text("Password") }, singleLine = true,
                visualTransformation = PasswordVisualTransformation(), modifier = Modifier.fillMaxWidth(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            )
            Banner(err)
            Button(enabled = !busy && user.isNotBlank() && pass.isNotEmpty(), modifier = Modifier.fillMaxWidth(), onClick = {
                busy = true; err = null
                scope.launch {
                    try {
                        Api.login(user, pass)
                        pass = ""
                        onSuccess()
                    } catch (e: ApiException) {
                        err = e.message
                    } finally { busy = false }
                }
            }) { Text(if (busy) "Signing in…" else "Sign in") }
            Column {
                Text("Server: ${Session.baseUrl}", style = MaterialTheme.typography.bodySmall)
                TextButton(onClick = onSettings) { Text("Change server") }
            }
        }
    }
}
