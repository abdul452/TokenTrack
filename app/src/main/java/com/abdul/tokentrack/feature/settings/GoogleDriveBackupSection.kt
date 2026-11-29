package com.abdul.tokentrack.feature.settings

import android.app.Activity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Restore
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import com.abdul.tokentrack.data.backup.DriveBackupFile
import com.abdul.tokentrack.data.backup.GoogleDriveBackupManager
import com.abdul.tokentrack.ui.theme.TokenTrackTheme
import com.google.android.gms.auth.api.identity.AuthorizationRequest
import com.google.android.gms.auth.api.identity.Identity
import com.google.android.gms.common.api.Scope
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private sealed interface PendingBackupAction {
    data object Load : PendingBackupAction
    data object Create : PendingBackupAction
    data class Restore(val backup: DriveBackupFile) : PendingBackupAction
    data class Delete(val backup: DriveBackupFile) : PendingBackupAction
}

@Composable
fun GoogleDriveBackupSection(
    modifier: Modifier = Modifier,
    onGoogleAccountNameChanged: (String) -> Unit = {},
    viewModel: GoogleDriveBackupViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val state by viewModel.uiState.collectAsState()
    LaunchedEffect(state.googleAccountName) {
        state.googleAccountName?.let(onGoogleAccountNameChanged)
    }
    var accessToken by remember { mutableStateOf<String?>(null) }
    var pendingAction by remember { mutableStateOf<PendingBackupAction?>(null) }
    var authError by remember { mutableStateOf<String?>(null) }
    var restoreConfirmation by remember { mutableStateOf<DriveBackupFile?>(null) }
    var deleteConfirmation by remember { mutableStateOf<DriveBackupFile?>(null) }

    fun executeAction(token: String) {
        accessToken = token
        viewModel.loadGoogleAccountName(token)
        when (val action = pendingAction) {
            PendingBackupAction.Load -> viewModel.loadBackups(token)
            PendingBackupAction.Create -> viewModel.createBackup(token)
            is PendingBackupAction.Restore -> viewModel.restoreBackup(token, action.backup)
            is PendingBackupAction.Delete -> viewModel.deleteBackup(token, action.backup)
            null -> Unit
        }
        pendingAction = null
    }

    val authorizationLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartIntentSenderForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            runCatching {
                Identity.getAuthorizationClient(context)
                    .getAuthorizationResultFromIntent(result.data)
            }.onSuccess { authorizationResult ->
                val token = authorizationResult.accessToken
                if (token.isNullOrBlank()) {
                    authError = "Google tidak memberikan access token. Coba otorisasi ulang."
                    pendingAction = null
                } else {
                    executeAction(token)
                }
            }.onFailure {
                authError = it.localizedMessage ?: "Otorisasi Google Drive gagal."
                pendingAction = null
            }
        } else {
            authError = "Izin Google Drive belum diberikan."
            pendingAction = null
        }
    }

    fun requestDriveAccess(action: PendingBackupAction) {
        pendingAction = action
        authError = null
        val request = AuthorizationRequest.builder()
            .setRequestedScopes(\n                listOf(\n                    Scope(GoogleDriveBackupManager.APP_DATA_SCOPE),\n                    Scope(GoogleDriveBackupManager.USERINFO_PROFILE_SCOPE)\n                )\n            )
            .build()
        Identity.getAuthorizationClient(context)
            .authorize(request)
            .addOnSuccessListener { authorizationResult ->
                if (authorizationResult.hasResolution()) {
                    val pendingIntent = authorizationResult.pendingIntent
                    if (pendingIntent == null) {
                        authError = "Permintaan izin Google tidak dapat dibuka."
                        pendingAction = null
                    } else {
                        authorizationLauncher.launch(
                            IntentSenderRequest.Builder(pendingIntent.intentSender).build()
                        )
                    }
                } else {
                    val token = authorizationResult.accessToken
                    if (token.isNullOrBlank()) {
                        authError = "Google tidak memberikan access token. Coba otorisasi ulang."
                        pendingAction = null
                    } else {
                        executeAction(token)
                    }
                }
            }
            .addOnFailureListener {
                authError = it.localizedMessage ?: "Tidak dapat mengakses Google Drive."
                pendingAction = null
            }
    }

    Card(modifier.fillMaxWidth()) {
        Column(
            Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.CloudUpload,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary
                )
                Text(
                    "Backup Google Drive",
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.padding(start = 8.dp).weight(1f)
                )
                Text("Maks. 5", style = MaterialTheme.typography.labelMedium)
            }
            Text(
                "Simpan salinan data meter, pembacaan, pembelian token, dan tarif di penyimpanan khusus TokenTrack.",
                style = MaterialTheme.typography.bodySmall
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { requestDriveAccess(PendingBackupAction.Create) },
                    enabled = !state.isBusy
                ) {
                    Icon(Icons.Default.CloudUpload, contentDescription = null, modifier = Modifier.size(18.dp))
                    Text(" Backup sekarang")
                }
                OutlinedButton(
                    onClick = { requestDriveAccess(PendingBackupAction.Load) },
                    enabled = !state.isBusy
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Text(" Muat backup")
                }
            }
            if (state.isBusy) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(Modifier.size(18.dp), strokeWidth = 2.dp)
                    Text(" Memproses backup...", style = MaterialTheme.typography.bodySmall)
                }
            }
            authError?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            state.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
            state.message?.let { Text(it, color = MaterialTheme.colorScheme.primary) }
            state.restoreSummary?.let { summary ->
                Text(
                    "Data dipulihkan: ${summary.meterCount} meter, ${summary.readingCount} pembacaan, " +
                        "${summary.purchaseCount} pembelian, ${summary.tariffCount} tarif.",
                    style = MaterialTheme.typography.bodySmall
                )
            }

            if (state.backups.isNotEmpty()) {
                HorizontalDivider()
                Text("Backup tersedia", style = MaterialTheme.typography.titleSmall)
                state.backups.forEach { backup ->
                    DriveBackupRow(
                        backup = backup,
                        enabled = !state.isBusy,
                        onRestore = { restoreConfirmation = backup },
                        onDelete = { deleteConfirmation = backup }
                    )
                }
            } else if (accessToken != null && !state.isBusy) {
                Text("Belum ada backup di Google Drive.", style = MaterialTheme.typography.bodySmall)
            }
            Text(
                "Catatan: foto hasil scan OCR belum termasuk dalam backup. Data lokal tetap menjadi sumber utama.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }

    restoreConfirmation?.let { backup ->
        AlertDialog(
            onDismissRequest = { restoreConfirmation = null },
            title = { Text("Pulihkan backup?") },
            text = {
                Text(
                    "Semua data lokal TokenTrack saat ini akan diganti dengan isi backup '${backup.name}'. " +
                        "Pastikan data saat ini sudah dicadangkan jika masih diperlukan."
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    restoreConfirmation = null
                    requestDriveAccess(PendingBackupAction.Restore(backup))
                }) { Text("Pulihkan") }
            },
            dismissButton = {
                TextButton(onClick = { restoreConfirmation = null }) { Text("Batal") }
            }
        )
    }

    deleteConfirmation?.let { backup ->
        AlertDialog(
            onDismissRequest = { deleteConfirmation = null },
            title = { Text("Hapus backup?") },
            text = { Text("Backup '${backup.name}' akan dihapus permanen dari penyimpanan TokenTrack.") },
            confirmButton = {
                TextButton(onClick = {
                    deleteConfirmation = null
                    requestDriveAccess(PendingBackupAction.Delete(backup))
                }) { Text("Hapus") }
            },
            dismissButton = {
                TextButton(onClick = { deleteConfirmation = null }) { Text("Batal") }
            }
        )
    }
}

@Composable
private fun DriveBackupRow(
    backup: DriveBackupFile,
    enabled: Boolean,
    onRestore: () -> Unit,
    onDelete: () -> Unit
) {
    val dateText = remember(backup.createdTime) {
        runCatching {
            DateTimeFormatter.ofPattern("dd MMM yyyy, HH:mm", Locale("id", "ID"))
                .withZone(ZoneId.systemDefault())
                .format(Instant.parse(backup.createdTime))
        }.getOrDefault(backup.createdTime)
    }
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Default.CloudDone, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
            Column(Modifier.weight(1f).padding(start = 8.dp)) {
                Text(dateText, style = MaterialTheme.typography.bodyMedium)
                Text(backup.name, style = MaterialTheme.typography.labelSmall)
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            TextButton(onClick = onRestore, enabled = enabled) {
                Icon(Icons.Default.Restore, contentDescription = null)
                Text(" Pulihkan")
            }
            TextButton(onClick = onDelete, enabled = enabled) {
                Icon(Icons.Default.DeleteOutline, contentDescription = null)
                Text(" Hapus")
            }
        }
    }
    HorizontalDivider()
}

@Preview(showBackground = true)
@Composable
private fun DriveBackupRowPreview() {
    TokenTrackTheme {
        DriveBackupRow(
            backup = DriveBackupFile(
                id = "preview",
                name = "tokentrack-backup-20261129.json",
                createdTime = "2026-11-29T04:00:00.000Z",
                sizeBytes = 4096
            ),
            enabled = true,
            onRestore = {},
            onDelete = {}
        )
    }
}
