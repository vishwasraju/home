package com.home.app.core.ui

import android.content.Intent
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class BackupUiState {
    object Idle : BackupUiState()
    object Processing : BackupUiState()
    data class Success(val message: String) : BackupUiState()
    data class Error(val error: String) : BackupUiState()
}

@HiltViewModel
class HomeBackupViewModel @Inject constructor(
    private val zipBackupManager: AppZipBackupManager
) : ViewModel() {

    private val _backupState = MutableStateFlow<BackupUiState>(BackupUiState.Idle)
    val backupState: StateFlow<BackupUiState> = _backupState.asStateFlow()

    /**
     * Creates a .zip backup of all content & images, saves to Downloads, and opens system Share picker.
     */
    fun createAndShareZipBackup(onIntentReady: (Intent) -> Unit) {
        viewModelScope.launch {
            _backupState.value = BackupUiState.Processing
            val result = zipBackupManager.createFullAppZip()
            if (result.isSuccess) {
                val zipFile = result.getOrThrow()
                val shareIntent = zipBackupManager.getShareIntent(zipFile)
                _backupState.value = BackupUiState.Success("Zip Backup Created & Saved to Downloads (${zipFile.name})")
                onIntentReady(Intent.createChooser(shareIntent, "Share / Save ZIP Backup"))
            } else {
                _backupState.value = BackupUiState.Error(result.exceptionOrNull()?.message ?: "Failed to create ZIP backup")
            }
        }
    }

    /**
     * Unpacks a .zip backup file selected by user and restores all records and photos.
     */
    fun restoreFromZipFile(uri: Uri) {
        viewModelScope.launch {
            _backupState.value = BackupUiState.Processing
            val result = zipBackupManager.restoreFromZipUri(uri)
            if (result.isSuccess) {
                _backupState.value = BackupUiState.Success(result.getOrDefault("Restored successfully from ZIP!"))
            } else {
                _backupState.value = BackupUiState.Error(result.exceptionOrNull()?.message ?: "Failed to restore from ZIP")
            }
        }
    }

    fun resetState() {
        _backupState.value = BackupUiState.Idle
    }
}
