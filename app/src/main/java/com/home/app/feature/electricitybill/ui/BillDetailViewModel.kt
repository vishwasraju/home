package com.home.app.feature.electricitybill.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.home.app.feature.electricitybill.data.model.ElectricityBill
import com.home.app.feature.electricitybill.data.repository.BillRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import javax.inject.Inject

sealed class BillDetailUiState {
    data object Loading : BillDetailUiState()
    data class Success(val bill: ElectricityBill) : BillDetailUiState()
    data class Error(val message: String) : BillDetailUiState()
}

@HiltViewModel
class BillDetailViewModel @Inject constructor(
    private val repository: BillRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val billId: String = checkNotNull(savedStateHandle.get<String>("billId"))

    val uiState: StateFlow<BillDetailUiState> = repository.getBillById(billId)
        .map<ElectricityBill?, BillDetailUiState> { bill -> 
            if (bill != null) BillDetailUiState.Success(bill) 
            else BillDetailUiState.Error("Bill not found") 
        }
        .catch { emit(BillDetailUiState.Error(it.message ?: "Error")) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = BillDetailUiState.Loading
        )
}
