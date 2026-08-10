package com.home.app.feature.electricitybill.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.home.app.feature.electricitybill.data.model.ElectricityBill
import com.home.app.feature.electricitybill.data.model.MeterProfile

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MonthDashboardScreen(
    monthId: String,
    onNavigateBack: () -> Unit,
    onNavigateToCamera: (monthId: String, houseId: String) -> Unit,
    onNavigateToDetail: (billId: String) -> Unit,
    viewModel: MonthDashboardViewModel = hiltViewModel()
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val meters = MeterProfile.ALL_METERS
    val billsMap = remember(state.bills) { state.bills.associateBy { it.houseId } }

    val tableScrollState = rememberScrollState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(
                            text = state.month?.monthName.orEmpty().ifBlank { "Billing Month" },
                            style = MaterialTheme.typography.titleLarge
                        )
                        if (!state.month?.dateFormatted.isNullOrBlank()) {
                            Text(
                                text = state.month!!.dateFormatted,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Section Title
            Text(
                text = "7 Apartment Meters",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp)
            )

            // 1. Grid of 7 Meter Cards
            Column(
                modifier = Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                meters.chunked(2).forEach { rowMeters ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        rowMeters.forEach { meter ->
                            val bill = billsMap[meter.id]
                            Box(modifier = Modifier.weight(1f)) {
                                MeterMonthCard(
                                    meter = meter,
                                    bill = bill,
                                    onClick = {
                                        if (bill != null) {
                                            onNavigateToDetail(bill.id)
                                        } else {
                                            onNavigateToCamera(monthId, meter.id)
                                        }
                                    }
                                )
                            }
                        }
                        if (rowMeters.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            // 2. Month Summary Table (Unified Scroll so all rows move together)
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Month Summary Table",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )

                    // Unified horizontal scroll container for the ENTIRE table
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(tableScrollState)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            // Table Header
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                TableHeaderCell("House", 90.dp)
                                TableHeaderCell("No", 60.dp)
                                TableHeaderCell("Ent. Units", 80.dp)
                                TableHeaderCell("Pres Rdg", 80.dp)
                                TableHeaderCell("Prev Rdg", 80.dp)
                                TableHeaderCell("Units", 70.dp)
                                TableHeaderCell("Cost (₹)", 85.dp)
                                TableHeaderCell("Due Date", 90.dp)
                            }

                            HorizontalDivider()

                            // Table Rows
                            meters.forEach { meter ->
                                val bill = billsMap[meter.id]
                                Row(
                                    modifier = Modifier
                                        .clickable {
                                            if (bill != null) onNavigateToDetail(bill.id)
                                            else onNavigateToCamera(monthId, meter.id)
                                        }
                                        .padding(vertical = 6.dp),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    TableDataCell(meter.houseName, 90.dp, isBold = true)
                                    TableDataCell(meter.houseNumber, 60.dp)
                                    TableDataCell(bill?.entitlementUnits?.toCleanString() ?: "—", 80.dp)
                                    TableDataCell(bill?.presentReading?.toCleanString() ?: "—", 80.dp)
                                    TableDataCell(bill?.previousReading?.toCleanString() ?: "—", 80.dp)
                                    TableDataCell(bill?.consumptionUnits?.toCleanString() ?: "—", 70.dp)
                                    TableDataCell(if (bill != null) "₹${"%.0f".format(bill.netPayable)}" else "—", 85.dp, isHighlight = bill != null)
                                    TableDataCell(bill?.dueDate?.ifBlank { "—" } ?: "—", 90.dp)
                                }
                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f))
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MeterMonthCard(
    meter: MeterProfile,
    bill: ElectricityBill?,
    onClick: () -> Unit
) {
    val isCompleted = bill != null
    val containerColor = if (isCompleted) {
        MaterialTheme.colorScheme.secondaryContainer
    } else {
        MaterialTheme.colorScheme.surfaceVariant
    }

    Card(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = meter.houseNumber,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                if (isCompleted) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Completed",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(18.dp)
                    )
                } else {
                    Icon(
                        imageVector = Icons.Default.CameraAlt,
                        contentDescription = "Pending",
                        tint = MaterialTheme.colorScheme.error,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            Text(
                text = meter.houseName,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )

            if (bill != null) {
                Text(
                    text = "₹ ${"%.2f".format(bill.netPayable)}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = "${bill.presentReading.toCleanString()} pres • ${bill.consumptionUnits.toCleanString()} units",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Text(
                    text = "+ Tap to capture bill",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "RR: ${meter.rrNumber}",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.6f)
                )
            }
        }
    }
}

@Composable
private fun TableHeaderCell(text: String, width: androidx.compose.ui.unit.Dp) {
    Text(
        text = text,
        style = MaterialTheme.typography.labelSmall,
        fontWeight = FontWeight.Bold,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.width(width),
        textAlign = TextAlign.Center
    )
}

@Composable
private fun TableDataCell(
    text: String,
    width: androidx.compose.ui.unit.Dp,
    isBold: Boolean = false,
    isHighlight: Boolean = false
) {
    Text(
        text = text,
        style = MaterialTheme.typography.bodySmall,
        fontWeight = if (isBold) FontWeight.Bold else FontWeight.Normal,
        color = if (isHighlight) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface,
        modifier = Modifier.width(width),
        textAlign = TextAlign.Center,
        maxLines = 1
    )
}

private fun Double.toCleanString(): String {
    return if (this == this.toLong().toDouble()) {
        this.toLong().toString()
    } else {
        "%.1f".format(this)
    }
}
