package com.home.app.core.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.home.app.core.ui.HomeScreen
import com.home.app.feature.documents.navigation.documentNavGraph
import com.home.app.feature.electricitybill.navigation.billNavGraph
import com.home.app.feature.grocery.navigation.groceryNavGraph
import com.home.app.feature.reminders.navigation.reminderNavGraph

@Composable
fun HomeNavGraph(
    navController: NavHostController = rememberNavController()
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Home.route
    ) {
        composable(route = Screen.Home.route) {
            HomeScreen(navController = navController)
        }

        // Electricity Bill feature screens
        billNavGraph(navController = navController)

        // Grocery feature screens
        groceryNavGraph(navController = navController)

        // Documents feature screens
        documentNavGraph(navController = navController)

        // Reminders feature screens
        reminderNavGraph(navController = navController)
    }
}
