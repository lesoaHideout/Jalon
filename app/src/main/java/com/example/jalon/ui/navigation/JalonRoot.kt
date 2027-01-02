package com.example.jalon.ui.navigation

import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.*
import com.example.jalon.ui.components.AuroraBackground
import com.example.jalon.ui.components.GlassPage
import com.example.jalon.ui.subjects.SubjectsScreen
import com.example.jalon.ui.tasks.TasksScreen
import com.example.jalon.ui.planning.PlanningScreen

@Composable
fun JalonRoot() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val current = backStackEntry?.destination

    val selectedIndex = TopDestination.entries
        .indexOfFirst { current?.hasRoute(it.route::class) == true }
        .coerceAtLeast(0)

    AuroraBackground {
        Scaffold(
            containerColor = Color.Transparent,
            contentColor = MaterialTheme.colorScheme.onBackground,
            bottomBar = {
                GlassNavBar(selectedIndex) { item ->
                    navController.navigate(item.route) {
                        popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                        launchSingleTop = true
                        restoreState = true
                    }
                }
            },
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = DashboardRoute,
                modifier = Modifier.padding(innerPadding),
                enterTransition = { fadeIn(tween(260)) + scaleIn(tween(260), initialScale = 0.96f) },
                exitTransition = { fadeOut(tween(160)) },
                popEnterTransition = { fadeIn(tween(260)) + scaleIn(tween(260), initialScale = 0.96f) },
                popExitTransition = { fadeOut(tween(160)) },
            ) {
                composable<DashboardRoute> { GlassPage(stringResource(TopDestination.Dashboard.label)) }
                composable<SubjectsRoute> { GlassPage(stringResource(TopDestination.Subjects.label)) }
                composable<TasksRoute> { GlassPage(stringResource(TopDestination.Tasks.label)) }
                composable<PlanningRoute> { GlassPage(stringResource(TopDestination.Planning.label)) }
                composable<DeadlinesRoute> { GlassPage(stringResource(TopDestination.Deadlines.label)) }
                composable<SubjectsRoute> { SubjectsScreen() }
                composable<TasksRoute> { TasksScreen() }
                composable<PlanningRoute> { PlanningScreen() }
            }
        }
    }
}