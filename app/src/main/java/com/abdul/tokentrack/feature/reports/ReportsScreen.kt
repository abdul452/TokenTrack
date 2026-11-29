package com.abdul.tokentrack.feature.reports

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material3.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.abdul.tokentrack.ui.theme.TokenTrackTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReportsScreen(
    monthLabel: String = "November 2026",
    usageKwh: String = "70,68 kWh",
    estimatedCost: String = "Rp102.137",
    averageDaily: String = "2,36 kWh / hari"
) {
    Scaffold(topBar = { TopAppBar(title = { Text("Laporan") }) }) { padding ->
        Column(
            Modifier.padding(padding).fillMaxSize().padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(monthLabel, style = MaterialTheme.typography.titleLarge)
            ReportMetricCard("Total pemakaian", usageKwh, "Berdasarkan selisih pembacaan meter")
            ReportMetricCard("Estimasi biaya", estimatedCost, "Perkiraan berdasarkan tarif yang berlaku")
            ReportMetricCard("Rata-rata harian", averageDaily, "Dihitung dari interval pembacaan valid")
            Text("Catatan: interval pemakaian dimasukkan ke bulan berdasarkan tanggal pembacaan penutup.", style = MaterialTheme.typography.bodySmall)
        }
    }
}

@Composable
private fun ReportMetricCard(title: String, value: String, detail: String) {
    ElevatedCard(Modifier.fillMaxWidth()) {
        ListItem(
            leadingContent = { Icon(Icons.Default.BarChart, contentDescription = null, tint = MaterialTheme.colorScheme.primary) },
            headlineContent = { Text(title) },
            supportingContent = { Text(detail) },
            trailingContent = { Text(value, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary) }
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun ReportsScreenPreview() {
    TokenTrackTheme { ReportsScreen() }
}
