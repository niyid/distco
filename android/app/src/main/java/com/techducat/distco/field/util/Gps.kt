package com.techducat.distco.field.util

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationListener
import android.location.LocationManager
import android.os.Bundle
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat

fun hasLocationPermission(ctx: Context) =
    ContextCompat.checkSelfPermission(ctx, Manifest.permission.ACCESS_FINE_LOCATION) == PackageManager.PERMISSION_GRANTED

/** Best last-known fix across providers (or null). */
@SuppressLint("MissingPermission")
fun lastKnownLocation(ctx: Context): Location? {
    if (!hasLocationPermission(ctx)) return null
    val lm = ctx.getSystemService(Context.LOCATION_SERVICE) as LocationManager
    return lm.getProviders(true).mapNotNull { runCatching { lm.getLastKnownLocation(it) }.getOrNull() }.maxByOrNull { it.time }
}

/**
 * Live location while the calling composable is on screen. [onFix] is called for every update
 * (used by the street mapper to record points); the returned state always holds the latest fix.
 */
@SuppressLint("MissingPermission")
@Composable
fun rememberLocation(minDistanceMeters: Float = 1f, onFix: ((Location) -> Unit)? = null): State<Location?> {
    val ctx = LocalContext.current
    val state = remember { mutableStateOf(lastKnownLocation(ctx)) }
    val callback = remember { mutableStateOf(onFix) }
    callback.value = onFix
    DisposableEffect(Unit) {
        val lm = ctx.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        val listener = object : LocationListener {
            override fun onLocationChanged(location: Location) {
                state.value = location
                callback.value?.invoke(location)
            }
            // Required on API < 30 (no default implementations in the platform interface).
            @Deprecated("Deprecated in Java")
            override fun onStatusChanged(provider: String?, status: Int, extras: Bundle?) {}
            override fun onProviderEnabled(provider: String) {}
            override fun onProviderDisabled(provider: String) {}
        }
        if (hasLocationPermission(ctx)) {
            for (p in listOf(LocationManager.GPS_PROVIDER, LocationManager.NETWORK_PROVIDER)) {
                if (lm.isProviderEnabled(p)) runCatching { lm.requestLocationUpdates(p, 1000L, minDistanceMeters, listener) }
            }
        }
        onDispose { runCatching { lm.removeUpdates(listener) } }
    }
    return state
}

/** Shows [content] once location permission is granted; otherwise asks for it. */
@Composable
fun RequireLocation(content: @Composable () -> Unit) {
    val ctx = LocalContext.current
    val granted = remember { mutableStateOf(hasLocationPermission(ctx)) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestMultiplePermissions()) {
        granted.value = hasLocationPermission(ctx)
    }
    if (granted.value) {
        content()
    } else {
        Column(
            Modifier.fillMaxSize().padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text("This screen needs your location to record GPS coordinates.")
            Button(onClick = {
                launcher.launch(arrayOf(Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION))
            }) { Text("Allow location") }
        }
    }
}
