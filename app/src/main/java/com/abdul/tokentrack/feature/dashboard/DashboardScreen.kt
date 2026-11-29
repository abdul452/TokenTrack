package com.abdul.tokentrack.feature.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.ElectricBolt
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.abdul.tokentrack.ui.theme.AppBackground
import com.abdul.tokentrack.ui.theme.Navy
import com.abdul.tokentrack.ui.theme.PrimaryBlue
import com.abdul.tokentrack.ui.theme.SoftBlue
import com.abdul.tokentrack.ui.theme.SoftGreen
import com.abdul.tokentrack.ui.theme.SoftPurple
import com.abdul.tokentrack.ui.theme.TextSecondary

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen() {
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text("Selamat datang 👋", style = MaterialTheme.typography.titleLarge)
                        Text(
                            "Pantau penggunaan listrikmu",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            )
        },
        containerColor = AppBackground
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            BalanceCard()
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                SummaryCard(
                    title = "Pemakaian bulan ini",
                    value = "Belum ada data",
                    supporting = "kWh",
                    background = SoftBlue,
                    icon = { Icon(Icons.Default.ElectricBolt, contentDescription = null, tint = PrimaryBlue) },
                    modifier = Modifier.weight(1f)
                )
                SummaryCard(
                    title = "Rata-rata harian",
                    value = "Belum ada data",
                    supporting = "kWh / hari",
                    background = SoftGreen,
                    icon = { Icon(Icons.Default.Speed, contentDescription = null, tint = Color(0xFF16A085)) },
                    modifier = Modifier.weight(1f)
                )
            }
            Text(
                "Aksi cepat",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                QuickActionCard(
                    title = "Catat pembelian",
                    subtitle = "Input nominal & kWh",
                    icon = { Icon(Icons.Default.Add, contentDescription = null, tint = PrimaryBlue) },
                    modifier = Modifier.weight(1f)
                )
                QuickActionCard(
                    title = "Scan meter",
                    subtitle = "Kamera dan OCR",
                    icon = { Icon(Icons.Default.CameraAlt, contentDescription = null, tint = PrimaryBlue) },
                    modifier = Modifier.weight(1f)
                )
            }
            Text(
                "Riwayat transaksi",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp)
            ) {
                Text(
                    "Belum ada transaksi. Tambahkan saldo awal meter untuk mulai menggunakan TokenTrack.",
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun BalanceCard() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = Navy)
    ) {
        Column(
            modifier = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                "SALDO TOKEN",
                color = Color(0xFFC7D5E8),
                style = MaterialTheme.typography.labelMedium
            )
            Text(
                "Belum ada saldo",
                color = Color.White,
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold
            )
            Text(
                "Tambahkan pembacaan meter awal untuk melihat saldo dan estimasi nilai energi.",
                color = Color(0xFFC7D5E8),
                style = MaterialTheme.typography.bodySmall
            )
            Spacer(Modifier.height(4.dp))
            Text(
                "Estimasi nilai energi: —",
                color = Color.White,
                style = MaterialTheme.typography.titleMedium
            )
            Text(
                "Status: menunggu pembacaan meter awal",
                color = Color(0xFFC7D5E8),
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}

@Composable
private fun SummaryCard(
    title: String,
    value: String,
    supporting: String,
    background: Color,
    icon: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = background)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            icon()
            Text(title, style = MaterialTheme.typography.labelMedium, color = TextSecondary)
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            Text(supporting, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
        }
    }
}

@Composable
private fun QuickActionCard(
    title: String,
    subtitle: String,
    icon: @Composable () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            icon()
            Text(title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
        }
    }
}


@androidx.compose.ui.tooling.preview.Preview(showBackground = true, showSystemUi = true)
@androidx.compose.runtime.Composable
private fun DashboardScreenPreview() {
    com.abdul.tokentrack.ui.theme.TokenTrackTheme {
        DashboardScreen()
    }
}
