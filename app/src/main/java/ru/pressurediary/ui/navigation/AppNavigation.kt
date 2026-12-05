package ru.pressurediary.ui.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.BarChart
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import ru.pressurediary.ui.about.AboutScreen
import ru.pressurediary.ui.detail.MeasurementDetailScreen
import ru.pressurediary.ui.form.MeasurementFormScreen
import ru.pressurediary.ui.history.HistoryScreen
import ru.pressurediary.ui.home.HomeScreen
import ru.pressurediary.ui.settings.SettingsScreen
import ru.pressurediary.ui.stats.StatsScreen

sealed class Screen(val route: String) {
    data object Home : Screen("home")
    data object History : Screen("history")
    data object Stats : Screen("stats")
    data object Settings : Screen("settings")
    data object About : Screen("about")

    data object Form : Screen("form?measurementId={measurementId}") {
        fun createRoute(measurementId: Long = -1L): String =
            "form?measurementId=$measurementId"
    }

    data object Detail : Screen("detail/{measurementId}") {
        fun createRoute(measurementId: Long): String = "detail/$measurementId"
    }
}

private enum class BottomItem(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    HOME(Screen.Home.route, "Главная", Icons.Outlined.Home),
    HISTORY(Screen.History.route, "История", Icons.Outlined.History),
    STATS(Screen.Stats.route, "Статистика", Icons.Outlined.BarChart),
    SETTINGS(Screen.Settings.route, "Настройки", Icons.Outlined.Settings)
}

@Composable
fun AppNavigation(
    openFormOnStart: Boolean = false,
    onOpenFormHandled: () -> Unit = {}
) {
    val navController = rememberNavController()

    LaunchedEffect(openFormOnStart) {
        if (openFormOnStart) {
            navController.navigate(Screen.Form.createRoute())
            onOpenFormHandled()
        }
    }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = BottomItem.entries.any { it.route == currentRoute }

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(windowInsets = WindowInsets(0, 0, 0, 0)) {
                    BottomItem.entries.forEach { item ->
                        val selected = currentRoute == item.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                if (!selected) {
                                    navController.navigate(item.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            icon = { Icon(item.icon, contentDescription = item.label) },
                            label = { Text(item.label) }
                        )
                    }
                }
            }
        },
        contentWindowInsets = WindowInsets(0, 0, 0, 0)
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(bottom = innerPadding.calculateBottomPadding()),
            enterTransition = { fadeIn(tween(200)) },
            exitTransition = { fadeOut(tween(150)) },
            popEnterTransition = { fadeIn(tween(200)) },
            popExitTransition = { fadeOut(tween(150)) }
        ) {
            composable(Screen.Home.route) {
                HomeScreen(
                    onAddMeasurement = {
                        navController.navigate(Screen.Form.createRoute())
                    },
                    onOpenMeasurement = { id ->
                        navController.navigate(Screen.Detail.createRoute(id))
                    },
                    onOpenHistory = {
                        navController.navigate(Screen.History.route) { launchSingleTop = true }
                    },
                    onOpenStats = {
                        navController.navigate(Screen.Stats.route) { launchSingleTop = true }
                    }
                )
            }

            composable(Screen.History.route) {
                HistoryScreen(
                    onOpenMeasurement = { id ->
                        navController.navigate(Screen.Detail.createRoute(id))
                    }
                )
            }

            composable(Screen.Stats.route) {
                StatsScreen()
            }

            composable(Screen.Settings.route) {
                SettingsScreen(
                    onOpenAbout = { navController.navigate(Screen.About.route) }
                )
            }

            composable(Screen.About.route) {
                AboutScreen(onBack = { navController.popBackStack() })
            }

            composable(
                route = Screen.Form.route,
                arguments = listOf(
                    navArgument("measurementId") {
                        type = NavType.LongType
                        defaultValue = -1L
                    }
                ),
                enterTransition = {
                    slideInVertically(animationSpec = tween(280)) { height -> height } +
                        fadeIn(tween(200))
                },
                exitTransition = { fadeOut(tween(150)) },
                popEnterTransition = { fadeIn(tween(200)) },
                popExitTransition = {
                    slideOutVertically(animationSpec = tween(240)) { height -> height } +
                        fadeOut(tween(180))
                }
            ) {
                MeasurementFormScreen(
                    onNavigateBack = { navController.popBackStack() }
                )
            }

            composable(
                route = Screen.Detail.route,
                arguments = listOf(
                    navArgument("measurementId") { type = NavType.LongType }
                ),
                enterTransition = {
                    slideInVertically(animationSpec = tween(280)) { height -> height } +
                        fadeIn(tween(200))
                },
                exitTransition = { fadeOut(tween(150)) },
                popEnterTransition = { fadeIn(tween(200)) },
                popExitTransition = {
                    slideOutVertically(animationSpec = tween(240)) { height -> height } +
                        fadeOut(tween(180))
                }
            ) {
                MeasurementDetailScreen(
                    onBack = { navController.popBackStack() },
                    onEdit = { id ->
                        navController.navigate(Screen.Form.createRoute(id))
                    }
                )
            }
        }
    }
}
