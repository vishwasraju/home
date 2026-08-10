package com.home.app.feature.electricitybill.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.home.app.feature.electricitybill.data.model.BillMonth
import com.home.app.feature.electricitybill.data.repository.BillRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import javax.inject.Inject

sealed class BillListUiState {
    data object Loading : BillListUiState()
    data class Success(val months: List<BillMonth>) : BillListUiState()
    data class Error(val message: String) : BillListUiState()
}

@HiltViewModel
class BillListViewModel @Inject constructor(
    private val repository: BillRepository
) : ViewModel() {

    private val _snackbarMessage = MutableStateFlow<String?>(null)
    val snackbarMessage: StateFlow<String?> = _snackbarMessage.asStateFlow()

    val uiState: StateFlow<BillListUiState> = repository.getBillMonths()
        .map<List<BillMonth>, BillListUiState> { months ->
            BillListUiState.Success(months)
        }
        .catch { emit(BillListUiState.Error(it.message ?: "Unknown error")) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = BillListUiState.Loading
        )

    fun clearSnackbar() {
        _snackbarMessage.value = null
    }
}
