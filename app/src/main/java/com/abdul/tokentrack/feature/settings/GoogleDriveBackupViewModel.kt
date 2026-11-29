package com.abdul.tokentrack.feature.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.abdul.tokentrack.data.backup.BackupRestoreSummary
import com.abdul.tokentrack.data.backup.DriveBackupFile
import com.abdul.tokentrack.data.backup.GoogleDriveBackupManager
import com.abdul.tokentrack.data.backup.JsonBackupExporter
import com.abdul.tokentrack.data.backup.JsonBackupImporter
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class GoogleDriveBackupUiState(
    val backups: List<DriveBackupFile> = emptyList(),
    val isBusy: Boolean = false,
    val message: String? = null,
    val error: String? = null,
    val restoreSummary: BackupRestoreSummary? = null,
    val googleAccountName: String? = null
)

@HiltViewModel
class GoogleDriveBackupViewModel @Inject constructor(
    private val exporter: JsonBackupExporter,
    private val importer: JsonBackupImporter,
    private val driveManager: GoogleDriveBackupManager
) : ViewModel() {
    private val _uiState = MutableStateFlow(GoogleDriveBackupUiState())
    val uiState: StateFlow<GoogleDriveBackupUiState> = _uiState.asStateFlow()

    fun loadGoogleAccountName(accessToken: String) {
        viewModelScope.launch {
            runCatching { driveManager.getGoogleAccountName(accessToken) }
                .onSuccess { name ->
                    if (!name.isNullOrBlank()) {
                        _uiState.update { it.copy(googleAccountName = name) }
                    }
                }
        }
    }

    fun loadBackups(accessToken: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true, error = null) }
            runCatching { driveManager.listBackups(accessToken) }
                .onSuccess { files ->
                    _uiState.update { it.copy(backups = files, isBusy = false) }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(isBusy = false, error = error.message ?: "Gagal memuat daftar backup.")
                    }
                }
        }
    }

    fun createBackup(accessToken: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true, error = null, message = null) }
            runCatching {
                val json = exporter.exportToJson().getOrThrow()
                driveManager.createBackup(accessToken, json)
                driveManager.listBackups(accessToken)
            }.onSuccess { files ->
                _uiState.update {
                    it.copy(
                        backups = files,
                        isBusy = false,
                        message = "Backup berhasil dibuat. Maksimal 5 versi disimpan."
                    )
                }
            }.onFailure { error ->
                _uiState.update {
                    it.copy(isBusy = false, error = error.message ?: "Backup gagal dibuat.")
                }
            }
        }
    }

    fun restoreBackup(accessToken: String, backup: DriveBackupFile) {
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true, error = null, message = null, restoreSummary = null) }
            runCatching {
                val json = driveManager.downloadBackup(accessToken, backup.id)
                importer.restore(json).getOrThrow()
            }.onSuccess { summary ->
                _uiState.update {
                    it.copy(
                        isBusy = false,
                        restoreSummary = summary,
                        message = "Restore berhasil. Data lokal sudah diganti dengan isi backup."
                    )
                }
            }.onFailure { error ->
                _uiState.update {
                    it.copy(isBusy = false, error = error.message ?: "Restore gagal.")
                }
            }
        }
    }

    fun deleteBackup(accessToken: String, backup: DriveBackupFile) {
        viewModelScope.launch {
            _uiState.update { it.copy(isBusy = true, error = null, message = null) }
            runCatching {
                driveManager.deleteBackup(accessToken, backup.id)
                driveManager.listBackups(accessToken)
            }.onSuccess { files ->
                _uiState.update { it.copy(backups = files, isBusy = false, message = "Backup dihapus.") }
            }.onFailure { error ->
                _uiState.update {
                    it.copy(isBusy = false, error = error.message ?: "Backup gagal dihapus.")
                }
            }
        }
    }

    fun clearFeedback() {
        _uiState.update { it.copy(message = null, error = null, restoreSummary = null) }
    }
}
