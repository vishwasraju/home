package com.home.app.feature.grocery.ui

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.home.app.feature.grocery.data.model.GroceryList
import com.home.app.feature.grocery.data.repository.GroceryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class GroceryDetailUiState {
    data object Loading : GroceryDetailUiState()
    data class Success(val groceryList: GroceryList) : GroceryDetailUiState()
    data class Error(val message: String) : GroceryDetailUiState()
}

@HiltViewModel
class GroceryChecklistDetailViewModel @Inject constructor(
    private val repository: GroceryRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    val listId: String = checkNotNull(savedStateHandle.get<String>("listId"))

    val uiState: StateFlow<GroceryDetailUiState> = repository.getGroceryListById(listId)
        .map<GroceryList?, GroceryDetailUiState> { list ->
            if (list != null) GroceryDetailUiState.Success(list)
            else GroceryDetailUiState.Error("Grocery list not found")
        }
        .catch { emit(GroceryDetailUiState.Error(it.message ?: "Failed to load list")) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = GroceryDetailUiState.Loading
        )

    fun toggleItem(itemId: String) {
        viewModelScope.launch {
            repository.toggleItemPurchased(listId, itemId)
        }
    }

    fun addItem(name: String) {
        viewModelScope.launch {
            repository.addItemToList(listId, name)
        }
    }

    fun deleteItem(itemId: String) {
        viewModelScope.launch {
            repository.deleteItemFromList(listId, itemId)
        }
    }

    fun deleteList(onDeleted: () -> Unit) {
        viewModelScope.launch {
            repository.deleteGroceryList(listId)
            onDeleted()
        }
    }
}
