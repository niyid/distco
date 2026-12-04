package com.techducat.distco.field

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.techducat.distco.field.data.Session
import com.techducat.distco.field.ui.CbtScreen
import com.techducat.distco.field.ui.CustomerSurveyScreen
import com.techducat.distco.field.ui.HomeScreen
import com.techducat.distco.field.ui.DistcoTheme
import com.techducat.distco.field.ui.LoginScreen
import com.techducat.distco.field.ui.NetworkCheckScreen
import com.techducat.distco.field.ui.PoleTransformerScreen
import com.techducat.distco.field.ui.SettingsScreen
import com.techducat.distco.field.ui.StreetMapperScreen
import com.techducat.distco.field.ui.SurveyScreen
import com.techducat.distco.field.ui.admin.AdminDashboardScreen
import com.techducat.distco.field.ui.admin.CreateCbtScreen
import com.techducat.distco.field.ui.admin.CreateScheduleScreen
import com.techducat.distco.field.ui.admin.ImportScreen
import com.techducat.distco.field.ui.admin.ScheduleDetailScreen
import com.techducat.distco.field.ui.admin.ScheduleListScreen

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Session.init(this)
        setContent { DistcoTheme { AppNav() } }
    }
}

@Composable
fun AppNav() {
    val nav = rememberNavController()
    val token = Session.token
    val start = when {
        Session.baseUrl.isBlank() -> "settings"
        token == null -> "login"
        else -> "home"
    }

    // Signed out (explicitly, or because the server said 401) -> back to the login screen.
    LaunchedEffect(token) {
        val route = nav.currentDestination?.route
        if (token == null && route != null && route != "login" && route != "settings") {
            nav.navigate("login") { popUpTo(0) }
        }
    }

    NavHost(nav, startDestination = start) {
        composable("settings") {
            SettingsScreen(onDone = {
                if (Session.token == null) nav.navigate("login") { popUpTo("settings") { inclusive = true } }
                else nav.popBackStack()
            }, canGoBack = Session.baseUrl.isNotBlank() && nav.previousBackStackEntry != null, onBack = { nav.popBackStack() })
        }
        composable("login") {
            LoginScreen(onSettings = { nav.navigate("settings") }, onSuccess = { nav.navigate("home") { popUpTo(0) } })
        }
        composable("home") { HomeScreen(onNavigate = { nav.navigate(it) }) }

        // field agent
        composable("survey/{type}", listOf(navArgument("type") { type = NavType.StringType })) {
            SurveyScreen(it.arguments?.getString("type") ?: "ADDRESS", onBack = { nav.popBackStack() })
        }
        composable("customer") { CustomerSurveyScreen(onBack = { nav.popBackStack() }) }
        composable("street") { StreetMapperScreen(onBack = { nav.popBackStack() }) }
        composable("assets") { PoleTransformerScreen(onBack = { nav.popBackStack() }) }
        composable("cbt") { CbtScreen(onBack = { nav.popBackStack() }) }
        composable("netcheck") { NetworkCheckScreen(onBack = { nav.popBackStack() }) }

        // admin
        composable("admin/dashboard") { AdminDashboardScreen(onBack = { nav.popBackStack() }) }
        composable("admin/schedules") { ScheduleListScreen(onBack = { nav.popBackStack() }, onOpen = { nav.navigate("admin/schedule/$it") }) }
        composable("admin/schedule/{id}", listOf(navArgument("id") { type = NavType.LongType })) {
            ScheduleDetailScreen(it.arguments?.getLong("id") ?: 0L, onBack = { nav.popBackStack() })
        }
        composable("admin/create") { CreateScheduleScreen(onBack = { nav.popBackStack() }) }
        composable("admin/cbt") { CreateCbtScreen(onBack = { nav.popBackStack() }) }
        composable("admin/import") { ImportScreen(onBack = { nav.popBackStack() }) }
    }
}
