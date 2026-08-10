package com.home.app.feature.electricitybill.ui

import android.content.Context
import android.net.Uri
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.home.app.feature.electricitybill.data.model.ElectricityBill
import com.home.app.feature.electricitybill.data.model.MeterProfile
import com.home.app.feature.electricitybill.data.repository.BillRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import javax.inject.Inject

sealed class ReviewUiState {
    data object Review : ReviewUiState()
    data object Saving : ReviewUiState()
    data class Saved(val billId: String) : ReviewUiState()
    data class Error(val message: String) : ReviewUiState()
}

data class ReviewFields(
    val month: String = "",
    val entitlementUnits: String = "",
    val presentReading: String = "",
    val previousReading: String = "",
    val consumptionUnits: String = "",
    val netPayable: String = "",
    val dueDate: String = ""
)

@HiltViewModel
class ReviewViewModel @Inject constructor(
    private val repository: BillRepository,
    @ApplicationContext private val context: Context,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    val monthId: String = savedStateHandle.get<String>("monthId") ?: ""
    val houseId: String = savedStateHandle.get<String>("houseId") ?: ""
    val photoUri: String = Uri.decode(savedStateHandle.get<String>("photoUri") ?: "")
    val meterProfile: MeterProfile? = MeterProfile.getById(houseId)

    private val _uiState = MutableStateFlow<ReviewUiState>(ReviewUiState.Review)
    val uiState: StateFlow<ReviewUiState> = _uiState.asStateFlow()

    private val _fields = MutableStateFlow(ReviewFields(
        month = SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(Date())
    ))
    val fields: StateFlow<ReviewFields> = _fields.asStateFlow()

    fun updateField(newFields: ReviewFields) {
        _fields.value = newFields
    }

    fun saveBill() {
        _uiState.value = ReviewUiState.Saving
        viewModelScope.launch {
            try {
                val f = _fields.value
                val meter = meterProfile
                val bill = ElectricityBill(
                    id = java.util.UUID.randomUUID().toString(),
                    monthId = monthId,
                    houseId = houseId,
                    houseName = meter?.houseName ?: houseId,
                    houseNumber = meter?.houseNumber ?: "",
                    rrNumber = meter?.rrNumber ?: "",
                    accId = meter?.accId ?: "",
                    month = f.month.ifBlank { "Billing Month" },
                    entitlementUnits = f.entitlementUnits.toDoubleOrNull() ?: 0.0,
                    presentReading = f.presentReading.toDoubleOrNull() ?: 0.0,
                    previousReading = f.previousReading.toDoubleOrNull() ?: 0.0,
                    consumptionUnits = f.consumptionUnits.toDoubleOrNull() ?: 0.0,
                    netPayable = f.netPayable.toDoubleOrNull() ?: 0.0,
                    dueDate = f.dueDate,
                    billImageUrl = photoUri
                )
                val parsedUri = Uri.parse(photoUri)
                val filePath = parsedUri.path ?: photoUri
                val file = File(filePath)
                val result = repository.saveBill(bill, file)
                result.onSuccess { id ->
                    _uiState.value = ReviewUiState.Saved(id)
                }.onFailure {
                    _uiState.value = ReviewUiState.Error("Save failed: ${it.message}")
                }
            } catch (e: Exception) {
                _uiState.value = ReviewUiState.Error("Save failed: ${e.message}")
            }
        }
    }
}
