package com.techducat.ibedc.streetmapper

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.lifecycleScope
import com.techducat.ibedc.streetmapper.data.local.SessionStore
import com.techducat.ibedc.streetmapper.ui.IbedcNavGraph
import com.techducat.ibedc.streetmapper.ui.theme.IbedcTheme
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.firstOrNull
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * Single-Activity host.
 *
 * Replaces:
 *  - Legacy SplashActivity  → handled in NavGraph start destination
 *  - Legacy LoginActivity   → LoginScreen composable
 *  - Legacy DashboardActivity / ScheduleActivity → ScheduleScreen composable
 *  - Legacy MainActivity (GPS capture) → MappingScreen composable
 */
@AndroidEntryPoint
class MainActivity : ComponentActivity() {

    @Inject lateinit var sessionStore: SessionStore

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            IbedcTheme {
                IbedcNavGraph()
            }
        }
    }
}
