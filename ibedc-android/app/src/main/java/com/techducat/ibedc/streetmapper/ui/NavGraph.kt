package com.techducat.ibedc.streetmapper.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.techducat.ibedc.streetmapper.data.model.StreetScheduleItem
import com.techducat.ibedc.streetmapper.ui.screens.auth.AuthViewModel
import com.techducat.ibedc.streetmapper.ui.screens.auth.LoginScreen
import com.techducat.ibedc.streetmapper.ui.screens.mapping.MappingScreen
import com.techducat.ibedc.streetmapper.ui.screens.schedule.ScheduleScreen

object Routes {
    const val LOGIN    = "login"
    const val SCHEDULE = "schedule/{agentId}"
    const val MAPPING  = "mapping/{itemId}/{agentId}/{streetDesc}/{communityDesc}"

    fun schedule(agentId: Long) = "schedule/$agentId"
    fun mapping(item: StreetScheduleItem, agentId: Long) =
        "mapping/${item.itemId}/$agentId/${item.streetDescription}/${item.communityDescription}"
}

/**
 * Replaces manual startActivity(Intent(...)) calls throughout the legacy codebase.
 * Each screen gets its own back-stack entry; the NavController handles Up navigation.
 */
@Composable
fun IbedcNavGraph(startLoggedIn: Boolean = false) {
    val navController = rememberNavController()
    val start = if (startLoggedIn) Routes.schedule(0L) else Routes.LOGIN

    NavHost(navController = navController, startDestination = if (startLoggedIn) "auto" else Routes.LOGIN) {

        composable(Routes.LOGIN) {
            LoginScreen(
                onLoginSuccess = {
                    // We need agentId – fetch from AuthViewModel after login
                    navController.navigate(Routes.schedule(0L)) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                }
            )
        }

        composable(
            route = Routes.SCHEDULE,
            arguments = listOf(navArgument("agentId") { type = NavType.LongType })
        ) { backStack ->
            val agentId = backStack.arguments?.getLong("agentId") ?: 0L
            ScheduleScreen(
                agentId = agentId,
                onItemSelected = { item ->
                    navController.navigate(Routes.mapping(item, agentId))
                }
            )
        }

        composable(
            route = Routes.MAPPING,
            arguments = listOf(
                navArgument("itemId")        { type = NavType.LongType },
                navArgument("agentId")       { type = NavType.LongType },
                navArgument("streetDesc")    { type = NavType.StringType },
                navArgument("communityDesc") { type = NavType.StringType }
            )
        ) { backStack ->
            val itemId        = backStack.arguments?.getLong("itemId") ?: 0L
            val agentId       = backStack.arguments?.getLong("agentId") ?: 0L
            val streetDesc    = backStack.arguments?.getString("streetDesc") ?: ""
            val communityDesc = backStack.arguments?.getString("communityDesc") ?: ""

            val item = StreetScheduleItem(
                itemId              = itemId,
                streetId            = 0L,
                streetDescription   = streetDesc,
                communityDescription = communityDesc,
                status              = null
            )

            MappingScreen(
                item = item,
                agentId = agentId,
                onComplete = { navController.popBackStack() }
            )
        }
    }
}
