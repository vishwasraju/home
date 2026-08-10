package com.home.app.feature.electricitybill.navigation

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.home.app.core.navigation.Screen
import com.home.app.feature.electricitybill.ui.BillDetailScreen
import com.home.app.feature.electricitybill.ui.CameraCaptureScreen
import com.home.app.feature.electricitybill.ui.MonthDashboardScreen
import com.home.app.feature.electricitybill.ui.MonthListScreen
import com.home.app.feature.electricitybill.ui.ReviewScreen

fun NavGraphBuilder.billNavGraph(navController: NavController) {

    // 1. Month List Screen (Landing screen for Electricity Bills)
    composable(Screen.BillList.route) {
        MonthListScreen(
            onNavigateBack = { navController.popBackStack(Screen.Home.route, false) },
            onNavigateToMonthDashboard = { monthId ->
                navController.navigate(Screen.MonthDashboard.createRoute(monthId))
            }
        )
    }

    // 2. Month Dashboard Screen (7 Meter Cards + Summary Table for selected Month)
    composable(
        route = Screen.MonthDashboard.route,
        arguments = listOf(
            navArgument("monthId") { type = NavType.StringType }
        )
    ) { backStackEntry ->
        val monthId = backStackEntry.arguments?.getString("monthId") ?: ""
        MonthDashboardScreen(
            monthId = monthId,
            onNavigateBack = { navController.popBackStack() },
            onNavigateToCamera = { mId, hId ->
                navController.navigate(Screen.CameraCapture.createRoute(mId, hId))
            },
            onNavigateToDetail = { billId ->
                navController.navigate(Screen.BillDetail.createRoute(billId))
            }
        )
    }

    // 3. Camera Capture Screen (for specific month & house)
    composable(
        route = Screen.CameraCapture.route,
        arguments = listOf(
            navArgument("monthId") { type = NavType.StringType },
            navArgument("houseId") { type = NavType.StringType }
        )
    ) { backStackEntry ->
        val monthId = backStackEntry.arguments?.getString("monthId") ?: ""
        val houseId = backStackEntry.arguments?.getString("houseId") ?: ""
        CameraCaptureScreen(
            monthId = monthId,
            houseId = houseId,
            onNavigateBack = { navController.popBackStack() },
            onPhotoCaptured = { uri ->
                navController.navigate(Screen.BillReview.createRoute(monthId, houseId, uri)) {
                    popUpTo(Screen.CameraCapture.route) { inclusive = true }
                }
            }
        )
    }

    // 4. Review Screen (OCR confirmation for specific month & house)
    composable(
        route = Screen.BillReview.route,
        arguments = listOf(
            navArgument("monthId") { type = NavType.StringType },
            navArgument("houseId") { type = NavType.StringType },
            navArgument("photoUri") { type = NavType.StringType }
        )
    ) { backStackEntry ->
        val monthId = backStackEntry.arguments?.getString("monthId") ?: ""
        ReviewScreen(
            onNavigateBack = { navController.popBackStack() },
            onNavigateToHistory = {
                val dashboardRoute = Screen.MonthDashboard.createRoute(monthId)
                navController.navigate(dashboardRoute) {
                    popUpTo(dashboardRoute) { inclusive = true }
                }
            }
        )
    }

    // 5. Bill Detail Screen
    composable(
        route = Screen.BillDetail.route,
        arguments = listOf(
            navArgument("billId") { type = NavType.StringType }
        )
    ) {
        BillDetailScreen(
            onNavigateBack = { navController.popBackStack() }
        )
    }
}
