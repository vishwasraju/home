package com.home.app.feature.documents.navigation

import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavType
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.home.app.core.navigation.Screen
import com.home.app.feature.documents.ui.AddEditDocumentScreen
import com.home.app.feature.documents.ui.DocumentCategoryScreen
import com.home.app.feature.documents.ui.DocumentDetailScreen
import com.home.app.feature.documents.ui.DocumentViewModel
import com.home.app.feature.documents.ui.PersonDocumentListScreen

fun NavGraphBuilder.documentNavGraph(navController: NavController) {
    // 1. Categories Screen (5 Person Cards: Manju, Ravi, Akash, Vishwas, Others)
    composable(Screen.DocumentCategories.route) {
        val viewModel: DocumentViewModel = hiltViewModel()
        DocumentCategoryScreen(
            viewModel = viewModel,
            onNavigateBack = { navController.popBackStack() },
            onCategoryClick = { personName ->
                navController.navigate(Screen.DocumentList.createRoute(personName))
            }
        )
    }

    // 2. Person Document List Screen (Shows documents for selected person)
    composable(
        route = Screen.DocumentList.route,
        arguments = listOf(
            navArgument("personName") { type = NavType.StringType }
        )
    ) { backStackEntry ->
        val personName = backStackEntry.arguments?.getString("personName") ?: ""
        val viewModel: DocumentViewModel = hiltViewModel()
        PersonDocumentListScreen(
            personName = personName,
            viewModel = viewModel,
            onNavigateBack = { navController.popBackStack() },
            onDocumentClick = { docId ->
                navController.navigate(Screen.DocumentDetail.createRoute(docId))
            },
            onAddDocumentClick = {
                navController.navigate(Screen.AddEditDocument.createRoute(personName))
            }
        )
    }

    // 3. Document Detail Screen (Matching User Diagram Layout)
    composable(
        route = Screen.DocumentDetail.route,
        arguments = listOf(
            navArgument("documentId") { type = NavType.StringType }
        )
    ) { backStackEntry ->
        val documentId = backStackEntry.arguments?.getString("documentId") ?: ""
        val viewModel: DocumentViewModel = hiltViewModel()
        DocumentDetailScreen(
            documentId = documentId,
            viewModel = viewModel,
            onNavigateBack = { navController.popBackStack() }
        )
    }

    // 4. Add/Edit Document Screen
    composable(
        route = Screen.AddEditDocument.route,
        arguments = listOf(
            navArgument("personName") { type = NavType.StringType },
            navArgument("docId") {
                type = NavType.StringType
                nullable = true
                defaultValue = null
            }
        )
    ) { backStackEntry ->
        val personName = backStackEntry.arguments?.getString("personName") ?: ""
        val docId = backStackEntry.arguments?.getString("docId")
        val viewModel: DocumentViewModel = hiltViewModel()
        AddEditDocumentScreen(
            personName = personName,
            docId = docId,
            viewModel = viewModel,
            onNavigateBack = { navController.popBackStack() }
        )
    }
}
