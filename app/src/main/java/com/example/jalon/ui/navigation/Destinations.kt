package com.example.jalon.ui.navigation

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.example.jalon.R
import kotlinx.serialization.Serializable

@Serializable data object DashboardRoute
@Serializable data object SubjectsRoute
@Serializable data object TasksRoute
@Serializable data object PlanningRoute
@Serializable data object DeadlinesRoute

enum class TopDestination(
    val route: Any,
    @StringRes val label: Int,
    @DrawableRes val icon: Int,
) {
    Dashboard(DashboardRoute, R.string.nav_dashboard, R.drawable.ic_home),
    Subjects(SubjectsRoute, R.string.nav_subjects, R.drawable.ic_book),
    Tasks(TasksRoute, R.string.nav_tasks, R.drawable.ic_task),
    Planning(PlanningRoute, R.string.nav_planning, R.drawable.ic_calendar),
    Deadlines(DeadlinesRoute, R.string.nav_deadlines, R.drawable.ic_flag),
}