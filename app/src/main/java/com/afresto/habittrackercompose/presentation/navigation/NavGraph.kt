package com.afresto.habittrackercompose.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.*
import androidx.navigation.compose.*
import com.afresto.habittrackercompose.presentation.add_edit.AddEditHabitScreen
import com.afresto.habittrackercompose.presentation.detail.HabitDetailScreen
import com.afresto.habittrackercompose.presentation.home.HomeScreen
import com.afresto.habittrackercompose.presentation.stats.StatsScreen
import com.afresto.habittrackercompose.presentation.user.UserScreen

sealed class Screen(val route: String) {
    data object Home : Screen("home")
    data object Stats : Screen("stats")
    data object Users : Screen("users")
    data object Detail : Screen("detail/{habitId}") {
        fun createRoute(id: Long) = "detail/$id"
    }
    data object AddEdit : Screen("add?habitId={habitId}") {
        fun createRoute(id: Long) = "add?habitId=$id"
    }
}

@Composable
fun HabitNavGraph(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Home.route,
        modifier = modifier
    ) {
        // 1. Home Screen
        composable(Screen.Home.route) {
            HomeScreen(
                onHabitClick = { navController.navigate(Screen.Detail.createRoute(it)) },
                onAddClick = { navController.navigate(Screen.AddEdit.createRoute(-1L)) },
                onStatsClick = { navController.navigate(Screen.Stats.route) },
                onUserClick = { navController.navigate(Screen.Users.route) }
            )
        }

        // 2. Detail Habit Screen
        composable(
            route = Screen.Detail.route,
            arguments = listOf(navArgument("habitId") { type = NavType.LongType })
        ) {
            HabitDetailScreen(
                onBack = { navController.popBackStack() },
                onEdit = { navController.navigate(Screen.AddEdit.createRoute(it)) }
            )
        }

        // 3. Add / Edit Habit Screen
        composable(
            route = Screen.AddEdit.route,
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

        // 4. Stats Screen
        composable(Screen.Stats.route) {
            StatsScreen(
                onBack = { navController.popBackStack() }
            )
        }

        // 5. User API Screen (Retrofit/Ktor)
        composable(Screen.Users.route) {
            UserScreen(
                onBack = { navController.popBackStack() }
            )
        }
    }
}
