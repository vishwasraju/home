package com.home.app.feature.electricitybill.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.home.app.feature.electricitybill.data.model.BillMonth
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MonthListScreen(
    onNavigateBack: () -> Unit,
    onNavigateToMonthDashboard: (String) -> Unit,
    viewModel: MonthListViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showAddMonthDialog by remember { mutableStateOf(false) }

    val defaultMonthName = SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(Date())
    val defaultDate = SimpleDateFormat("dd MMMM yyyy", Locale.getDefault()).format(Date())

    var newMonthName by remember { mutableStateOf(defaultMonthName) }
    var newDateFormatted by remember { mutableStateOf(defaultDate) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Electricity Bills", style = MaterialTheme.typography.titleLarge)
                        Text(
                            "Select or create a billing month",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = {
                    newMonthName = SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(Date())
                    newDateFormatted = SimpleDateFormat("dd MMMM yyyy", Locale.getDefault()).format(Date())
                    showAddMonthDialog = true
                },
                icon = { Icon(Icons.Default.Add, contentDescription = "New Billing Month") },
                text = { Text("New Month") }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when (val state = uiState) {
                is MonthListUiState.Loading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
                is MonthListUiState.Success -> {
                    if (state.months.isEmpty()) {
                        Column(
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(32.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.CalendarMonth,
                                contentDescription = null,
                                modifier = Modifier.size(64.dp),
                                tint = MaterialTheme.colorScheme.primary.copy(alpha = 0.6f)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "No billing months created yet",
                                style = MaterialTheme.typography.titleMedium,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                text = "Tap '+ New Month' to start entering bills for all 7 apartment meters.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                textAlign = TextAlign.Center
                            )
                            Spacer(modifier = Modifier.height(24.dp))
                            Button(
                                onClick = {
                                    viewModel.createNewMonth(defaultMonthName, defaultDate) { monthId ->
                                        onNavigateToMonthDashboard(monthId)
                                    }
                                }
                            ) {
                                Text("Start $defaultMonthName")
                            }
                        }
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(state.months, key = { it.id }) { month ->
                                MonthCard(
                                    month = month,
                                    onClick = { onNavigateToMonthDashboard(month.id) }
                                )
                            }
                        }
                    }
                }
                is MonthListUiState.Error -> {
                    Text(
                        text = state.message,
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.align(Alignment.Center)
                    )
                }
            }

            // Dialog to add new billing month
            if (showAddMonthDialog) {
                AlertDialog(
                    onDismissRequest = { showAddMonthDialog = false },
                    title = { Text("Create New Billing Month") },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text(
                                text = "Set the billing month and date for entering all 7 apartment meters:",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            OutlinedTextField(
                                value = newMonthName,
                                onValueChange = { newMonthName = it },
                                label = { Text("Billing Month Name") },
                                placeholder = { Text("e.g. July 2025") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = newDateFormatted,
                                onValueChange = { newDateFormatted = it },
                                label = { Text("Billing Date") },
                                placeholder = { Text("e.g. 15 July 2025") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                showAddMonthDialog = false
                                if (newMonthName.isNotBlank()) {
                                    viewModel.createNewMonth(newMonthName, newDateFormatted) { monthId ->
                                        onNavigateToMonthDashboard(monthId)
                                    }
                                }
                            }
                        ) {
                            Text("Create & Start")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showAddMonthDialog = false }) {
                            Text("Cancel")
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun MonthCard(
    month: BillMonth,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Icon(
                        imageVector = Icons.Default.CalendarMonth,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(12.dp)
                    )
                }
                Column {
                    Text(
                        text = month.monthName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    if (month.dateFormatted.isNotBlank()) {
                        Text(
                            text = month.dateFormatted,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = "7 Apartment Meters",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
