package com.example.jalon.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.*
import com.example.jalon.ui.components.AgendaPage

@Composable
fun JalonRoot() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val current = backStackEntry?.destination

    Scaffold(
        bottomBar = {
            NavigationBar {
                TopDestination.entries.forEach { item ->
                    NavigationBarItem(
                        selected = current?.hasRoute(item.route::class) == true,
                        onClick = {
                            navController.navigate(item.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(painterResource(item.icon), contentDescription = null) },
                        label = { Text(stringResource(item.label)) },
                    )
                }
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = DashboardRoute,
            modifier = Modifier.padding(innerPadding),
        ) {
            composable<DashboardRoute> { AgendaPage(stringResource(TopDestination.Dashboard.label)) }
            composable<SubjectsRoute> { AgendaPage(stringResource(TopDestination.Subjects.label)) }
            composable<TasksRoute> { AgendaPage(stringResource(TopDestination.Tasks.label)) }
            composable<PlanningRoute> { AgendaPage(stringResource(TopDestination.Planning.label)) }
            composable<DeadlinesRoute> { AgendaPage(stringResource(TopDestination.Deadlines.label)) }
        }
    }
}