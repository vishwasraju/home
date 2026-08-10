package com.home.app.feature.reminders.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.home.app.feature.reminders.data.model.ReminderItem
import com.home.app.feature.reminders.data.repository.ReminderRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ReminderViewModel @Inject constructor(
    private val repository: ReminderRepository
) : ViewModel() {

    val reminders: StateFlow<List<ReminderItem>> = repository.getReminders()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val upcomingReminders: StateFlow<List<ReminderItem>> = reminders
        .map { list ->
            list.filter { !it.isCompleted && it.triggerTime >= System.currentTimeMillis() }
                .sortedBy { it.triggerTime }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    val pastOrCompletedReminders: StateFlow<List<ReminderItem>> = reminders
        .map { list ->
            list.filter { it.isCompleted || it.triggerTime < System.currentTimeMillis() }
                .sortedByDescending { it.triggerTime }
        }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun getReminderById(id: String): Flow<ReminderItem?> {
        return repository.getReminderById(id)
    }

    fun saveReminder(
        reminder: ReminderItem,
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            val result = repository.saveReminder(reminder)
            if (result.isSuccess) {
                onSuccess()
            } else {
                onError(result.exceptionOrNull()?.message ?: "Failed to save reminder")
            }
        }
    }

    fun toggleCompleted(reminderId: String, isCompleted: Boolean) {
        viewModelScope.launch {
            repository.toggleCompleted(reminderId, isCompleted)
        }
    }

    fun deleteReminder(reminderId: String) {
        viewModelScope.launch {
            repository.deleteReminder(reminderId)
        }
    }
}
