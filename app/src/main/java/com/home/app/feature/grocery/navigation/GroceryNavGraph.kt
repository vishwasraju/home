package com.home.app.feature.grocery.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.home.app.core.navigation.Screen
import com.home.app.feature.grocery.ui.GroceryChecklistDetailScreen
import com.home.app.feature.grocery.ui.GroceryListScreen

fun NavGraphBuilder.groceryNavGraph(navController: NavController) {
    composable(Screen.GroceryList.route) {
        GroceryListScreen(
            onNavigateBack = { navController.popBackStack(Screen.Home.route, false) },
            onNavigateToDetail = { listId ->
                navController.navigate(Screen.GroceryDetail.createRoute(listId))
            }
        )
    }

    composable(
        route = Screen.GroceryDetail.route,
        arguments = listOf(
            navArgument("listId") { type = NavType.StringType }
        )
    ) {
        GroceryChecklistDetailScreen(
            onNavigateBack = { navController.popBackStack() }
        )
    }
}
