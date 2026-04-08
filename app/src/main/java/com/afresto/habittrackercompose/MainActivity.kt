package com.afresto.habittrackercompose

import android.app.Application
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.navigation.*
import androidx.navigation.compose.*
import com.afresto.habittrackercompose.presentation.add_edit.AddEditHabitScreen
import com.afresto.habittrackercompose.presentation.detail.HabitDetailScreen
import com.afresto.habittrackercompose.presentation.home.HomeScreen
import com.afresto.habittrackercompose.presentation.stats.StatsScreen
import com.afresto.habittrackercompose.ui.theme.HabitTrackerTheme
import dagger.hilt.android.AndroidEntryPoint
import dagger.hilt.android.HiltAndroidApp

// ── Application ──────────────────────────────────────────────
@HiltAndroidApp
class HabitTrackerApp : Application()

// ── MainActivity ─────────────────────────────────────────────
@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            HabitTrackerTheme {
                HabitNavGraph()
            }
        }
    }
}

// ── Navigation ───────────────────────────────────────────────
private object Routes {
    const val HOME   = "home"
    const val DETAIL = "detail/{habitId}"
    const val ADD    = "add?habitId={habitId}"
    const val STATS  = "stats"
    
    fun detail(id: Long) = "detail/$id"
    fun edit(id: Long) = "add?habitId=$id"
    fun add() = "add?habitId=-1"
}

@Composable
private fun HabitNavGraph(navController: NavHostController = rememberNavController()) {
    NavHost(navController, startDestination = Routes.HOME) {
        composable(Routes.HOME) {
            HomeScreen(
                onHabitClick  = { navController.navigate(Routes.detail(it)) },
                onAddClick    = { navController.navigate(Routes.add()) },
                onStatsClick  = { navController.navigate(Routes.STATS) }
            )
        }
        composable(
            Routes.DETAIL,
            arguments = listOf(navArgument("habitId") { type = NavType.LongType })
        ) {
            HabitDetailScreen(
                onBack = { navController.popBackStack() },
                onEdit = { navController.navigate(Routes.edit(it)) }
            )
        }
        composable(
            Routes.ADD,
            arguments = listOf(
                navArgument("habitId") { 
                    type = NavType.LongType
                    defaultValue = -1L 
                }
            )
        ) {
            AddEditHabitScreen(
                onBack = { navController.popBackStack() }
            )
        }
        composable(Routes.STATS) {
            StatsScreen(
                onBack = { navController.popBackStack() }
            )
        }
    }
}
