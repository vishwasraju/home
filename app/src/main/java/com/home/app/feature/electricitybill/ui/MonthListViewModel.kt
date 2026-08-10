package com.home.app.feature.electricitybill.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.home.app.feature.electricitybill.data.model.BillMonth
import com.home.app.feature.electricitybill.data.repository.BillRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

sealed class MonthListUiState {
    data object Loading : MonthListUiState()
    data class Success(val months: List<BillMonth>) : MonthListUiState()
    data class Error(val message: String) : MonthListUiState()
}

@HiltViewModel
class MonthListViewModel @Inject constructor(
    private val repository: BillRepository
) : ViewModel() {

    val uiState: StateFlow<MonthListUiState> = repository.getBillMonths()
        .map<List<BillMonth>, MonthListUiState> { months ->
            MonthListUiState.Success(months)
        }
        .catch { emit(MonthListUiState.Error(it.message ?: "Failed to load billing months")) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = MonthListUiState.Loading
        )

    fun createNewMonth(monthName: String, dateFormatted: String, onCreated: (String) -> Unit) {
        viewModelScope.launch {
            val result = repository.createBillMonth(monthName, dateFormatted)
            result.onSuccess { month ->
                onCreated(month.id)
            }
        }
    }

    fun deleteMonth(monthId: String) {
        viewModelScope.launch {
            repository.deleteBillMonth(monthId)
        }
    }
}
