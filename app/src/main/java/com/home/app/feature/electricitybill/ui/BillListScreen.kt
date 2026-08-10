package com.home.app.feature.electricitybill.ui

import androidx.compose.runtime.Composable
import androidx.hilt.navigation.compose.hiltViewModel

@Composable
fun BillListScreen(
    onNavigateBack: () -> Unit,
    onNavigateToMonthDashboard: (String) -> Unit,
    viewModel: BillListViewModel = hiltViewModel()
) {
    MonthListScreen(
        onNavigateBack = onNavigateBack,
        onNavigateToMonthDashboard = onNavigateToMonthDashboard
    )
}
