package com.home.app.feature.reminders.navigation

import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.home.app.core.navigation.Screen
import com.home.app.feature.reminders.ui.AddEditReminderScreen
import com.home.app.feature.reminders.ui.ReminderListScreen
import com.home.app.feature.reminders.ui.ReminderViewModel

fun NavGraphBuilder.reminderNavGraph(navController: NavController) {
    // 1. Reminders List Screen
    composable(Screen.ReminderList.route) {
        val viewModel: ReminderViewModel = hiltViewModel()
        ReminderListScreen(
            viewModel = viewModel,
            onNavigateBack = { navController.popBackStack() },
            onAddReminderClick = {
                navController.navigate(Screen.AddEditReminder.createRoute())
            }
        )
    }

    // 2. Add / Edit Reminder Screen
    composable(
        route = Screen.AddEditReminder.route,
        arguments = listOf(
            navArgument("reminderId") {
                type = NavType.StringType
                nullable = true
                defaultValue = null
            }
        )
    ) {
        val viewModel: ReminderViewModel = hiltViewModel()
        AddEditReminderScreen(
            viewModel = viewModel,
            onNavigateBack = { navController.popBackStack() }
        )
    }
}
