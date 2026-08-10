package com.home.app.feature.grocery.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.home.app.feature.grocery.data.model.GroceryList
import com.home.app.feature.grocery.data.repository.GroceryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class GroceryListUiState {
    data object Loading : GroceryListUiState()
    data class Success(val lists: List<GroceryList>) : GroceryListUiState()
    data class Error(val message: String) : GroceryListUiState()
}

@HiltViewModel
class GroceryListViewModel @Inject constructor(
    private val repository: GroceryRepository
) : ViewModel() {

    val uiState: StateFlow<GroceryListUiState> = repository.getGroceryLists()
        .map<List<GroceryList>, GroceryListUiState> { lists ->
            GroceryListUiState.Success(lists)
        }
        .catch { emit(GroceryListUiState.Error(it.message ?: "Failed to load grocery lists")) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = GroceryListUiState.Loading
        )

    fun createList(title: String, itemsText: String, onCreated: (String) -> Unit) {
        viewModelScope.launch {
            val result = repository.createGroceryList(title, itemsText)
            result.onSuccess { id ->
                onCreated(id)
            }
        }
    }

    fun deleteList(listId: String) {
        viewModelScope.launch {
            repository.deleteGroceryList(listId)
        }
    }
}
