package com.techducat.ibedc.streetmapper.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import android.os.Build

// IBEDC brand green
private val IbedcGreen       = Color(0xFF1B6B35)
private val IbedcGreenLight  = Color(0xFF4CAF72)
private val IbedcGreenDark   = Color(0xFF0D3D1E)
private val IbedcAmber       = Color(0xFFF9A825)

private val LightColors = lightColorScheme(
    primary          = IbedcGreen,
    onPrimary        = Color.White,
    primaryContainer = IbedcGreenLight,
    onPrimaryContainer = IbedcGreenDark,
    secondary        = IbedcAmber,
    onSecondary      = Color.Black,
    tertiary         = IbedcGreenLight
)

private val DarkColors = darkColorScheme(
    primary          = IbedcGreenLight,
    onPrimary        = Color.Black,
    primaryContainer = IbedcGreenDark,
    onPrimaryContainer = IbedcGreenLight,
    secondary        = IbedcAmber,
    onSecondary      = Color.Black
)

@Composable
fun IbedcTheme(
    darkTheme: Boolean = false,
    // Dynamic colour (Android 12+)
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context)
            else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColors
        else      -> LightColors
    }

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
