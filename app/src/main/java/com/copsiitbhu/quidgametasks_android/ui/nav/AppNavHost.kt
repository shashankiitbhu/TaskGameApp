package com.copsiitbhu.quidgametasks_android.ui.nav

import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import com.copsiitbhu.quidgametasks_android.ui.screens.StatsScreen
import com.copsiitbhu.quidgametasks_android.ui.screens.TaskScreen
import com.copsiitbhu.quidgametasks_android.ui.screens.WaiverScreen
import com.copsiitbhu.quidgametasks_android.vm.TaskViewModel

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavOptionsBuilder
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

@Composable
fun AppNavHost(startDestination: String = NavRoutes.HOME) {
    val navController = rememberNavController()
    val vm: TaskViewModel = hiltViewModel()

    NavHost(navController = navController, startDestination = startDestination,
            modifier = Modifier.padding(0.dp) ) {
        // WAIVER is included as a route but NOT reachable via UI navigation (only by startDestination or explicit app logic).
        composable(NavRoutes.WAIVER) {
            WaiverScreen(onAccept = {
                // After acceptance we navigate to HOME and clear backstack so Back won't return here
                navController.navigate(NavRoutes.HOME) {
                    popUpTo(NavRoutes.WAIVER) { inclusive = true } // clear waiver from backstack
                }
            })
        }

        composable(NavRoutes.HOME) {
            // Home screen / Task list. Make sure there's no UI entry (bottom bar / menu) that links to WAIVER.
            TaskScreen(viewModel = vm, onOpenStats = { navController.navigate(NavRoutes.STATS) })
        }

        composable(NavRoutes.STATS) {
            StatsScreen(vm)
        }
    }
}
