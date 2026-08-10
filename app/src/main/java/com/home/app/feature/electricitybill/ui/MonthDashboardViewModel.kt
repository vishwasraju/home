package com.home.app.feature.electricitybill.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.home.app.feature.electricitybill.data.model.BillMonth
import com.home.app.feature.electricitybill.data.model.ElectricityBill
import com.home.app.feature.electricitybill.data.repository.BillRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.*
import javax.inject.Inject

data class MonthDashboardUiState(
    val month: BillMonth? = null,
    val bills: List<ElectricityBill> = emptyList(),
    val totalCost: Double = 0.0,
    val totalUnits: Double = 0.0,
    val completedCount: Int = 0
)

@HiltViewModel
class MonthDashboardViewModel @Inject constructor(
    private val repository: BillRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    val monthId: String = savedStateHandle.get<String>("monthId") ?: ""

    val uiState: StateFlow<MonthDashboardUiState> = combine(
        repository.getBillMonths(),
        repository.getBillsByMonthId(monthId)
    ) { months, bills ->
        val currentMonth = months.find { it.id == monthId }
        val totalCost = bills.sumOf { it.netPayable }
        val totalUnits = bills.sumOf { it.consumptionUnits }
        val completedCount = bills.distinctBy { it.houseId }.size

        MonthDashboardUiState(
            month = currentMonth,
            bills = bills,
            totalCost = totalCost,
            totalUnits = totalUnits,
            completedCount = completedCount
        )
    }.catch {
        emit(MonthDashboardUiState())
    }.flowOn(Dispatchers.IO)
    .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MonthDashboardUiState()
    )
}
