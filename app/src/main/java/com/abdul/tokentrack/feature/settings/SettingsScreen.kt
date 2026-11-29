package com.abdul.tokentrack.feature.settings

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.ElectricMeter
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.abdul.tokentrack.ui.theme.TokenTrackTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    meterName: String = "Rumah",
    powerCapacity: String = "1.300 VA",
    tariff: String = "Rp1.444,70 / kWh"
) {
    Scaffold(topBar = { TopAppBar(title = { Text("Pengaturan") }) }) { padding ->
        Column(
            Modifier.padding(padding).fillMaxSize().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SettingsRow(Icons.Default.ElectricMeter, "Data meter", "$meterName • $powerCapacity")
            SettingsRow(Icons.Default.Tune, "Tarif listrik", tariff)
            SettingsRow(Icons.Default.CloudUpload, "Backup & restore", "Cadangkan data ke Google Drive")
            SettingsRow(Icons.Default.Person, "Akun Google", "Belum terhubung")
            Text("TokenTrack menyimpan data secara lokal dan dapat digunakan offline.", style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun SettingsRow(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, subtitle: String) {
    ElevatedCard(Modifier.fillMaxWidth()) {
        ListItem(
            leadingContent = { Icon(icon, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
            headlineContent = { Text(title) },
            supportingContent = { Text(subtitle) }
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SettingsScreenPreview() {
    TokenTrackTheme { SettingsScreen() }
}
