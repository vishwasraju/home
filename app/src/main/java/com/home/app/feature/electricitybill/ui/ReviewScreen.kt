package com.home.app.feature.electricitybill.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil3.compose.AsyncImage
import com.home.app.feature.electricitybill.ui.components.FieldInput

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReviewScreen(
    onNavigateBack: () -> Unit,
    onNavigateToHistory: () -> Unit,
    viewModel: ReviewViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val fields by viewModel.fields.collectAsStateWithLifecycle()
    val meter = viewModel.meterProfile
    
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(uiState) {
        when (val state = uiState) {
            is ReviewUiState.Saved -> {
                onNavigateToHistory()
            }
            is ReviewUiState.Error -> {
                snackbarHostState.showSnackbar(state.message)
            }
            else -> {}
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text("Enter Bill Details") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        },
        bottomBar = {
            if (uiState is ReviewUiState.Review || uiState is ReviewUiState.Error) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    OutlinedButton(
                        onClick = onNavigateBack,
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Retake Photo")
                    }
                    Button(
                        onClick = { viewModel.saveBill() },
                        modifier = Modifier.weight(1f),
                        enabled = true
                    ) {
                        Text("Save Bill")
                    }
                }
            }
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            when (uiState) {
                is ReviewUiState.Saving -> {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        CircularProgressIndicator()
                        Spacer(modifier = Modifier.height(16.dp))
                        Text("Saving bill...")
                    }
                }
                else -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Bill photo thumbnail (if photo available)
                        if (viewModel.photoUri.isNotBlank()) {
                            AsyncImage(
                                model = viewModel.photoUri,
                                contentDescription = "Bill Thumbnail",
                                contentScale = ContentScale.Fit,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(max = 240.dp)
                            )
                        }

                        // Meter info card (read-only)
                        if (meter != null) {
                            Card(
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = MaterialTheme.colorScheme.primaryContainer
                                )
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        "Meter Info",
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = MaterialTheme.colorScheme.onPrimaryContainer
                                    )
                                    HorizontalDivider(
                                        modifier = Modifier.padding(vertical = 4.dp),
                                        color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.2f)
                                    )
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column {
                                            Text("House", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f))
                                            Text(meter.houseName, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                                        }
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text("Number", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f))
                                            Text(meter.houseNumber, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onPrimaryContainer)
                                        }
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column {
                                            Text("RR Number", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f))
                                            Text(meter.rrNumber, color = MaterialTheme.colorScheme.onPrimaryContainer)
                                        }
                                        Column(horizontalAlignment = Alignment.End) {
                                            Text("Account ID", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f))
                                            Text(meter.accId, color = MaterialTheme.colorScheme.onPrimaryContainer)
                                        }
                                    }
                                }
                            }
                        }

                        // Month field
                        FieldInput(
                            value = fields.month,
                            onValueChange = { viewModel.updateField(fields.copy(month = it)) },
                            label = "Billing Month",
                            placeholder = "e.g. July 2025"
                        )

                        // Manual entry fields
                        FieldInput(
                            value = fields.entitlementUnits,
                            onValueChange = { viewModel.updateField(fields.copy(entitlementUnits = it)) },
                            label = "Entitlement Units",
                            keyboardType = KeyboardType.Number
                        )
                        FieldInput(
                            value = fields.presentReading,
                            onValueChange = { viewModel.updateField(fields.copy(presentReading = it)) },
                            label = "Present Reading (Pres Rdg)",
                            keyboardType = KeyboardType.Number
                        )
                        FieldInput(
                            value = fields.previousReading,
                            onValueChange = { viewModel.updateField(fields.copy(previousReading = it)) },
                            label = "Previous Reading (Prev Rdg)",
                            keyboardType = KeyboardType.Number
                        )
                        FieldInput(
                            value = fields.consumptionUnits,
                            onValueChange = { viewModel.updateField(fields.copy(consumptionUnits = it)) },
                            label = "Consumption (Units)",
                            keyboardType = KeyboardType.Number
                        )
                        FieldInput(
                            value = fields.netPayable,
                            onValueChange = { viewModel.updateField(fields.copy(netPayable = it)) },
                            label = "Cost / Net Payable",
                            keyboardType = KeyboardType.Number,
                            prefix = "₹ "
                        )
                        FieldInput(
                            value = fields.dueDate,
                            onValueChange = { viewModel.updateField(fields.copy(dueDate = it)) },
                            label = "Due Date",
                            placeholder = "dd/MM/yyyy"
                        )
                    }
                }
            }
        }
    }
}
