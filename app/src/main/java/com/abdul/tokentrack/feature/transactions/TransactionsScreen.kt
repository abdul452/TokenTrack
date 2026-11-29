package com.abdul.tokentrack.feature.transactions

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material3.*
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.tooling.preview.Preview
import com.abdul.tokentrack.ui.theme.TokenTrackTheme

data class TransactionUiModel(val title: String, val subtitle: String, val amount: String, val isPurchase: Boolean)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionsScreen(transactions: List<TransactionUiModel> = emptyList()) {
    Scaffold(
        topBar = { TopAppBar(title = { Text("Transaksi") }) },
        floatingActionButton = { FloatingActionButton(onClick = {}) { Icon(Icons.Default.Bolt, contentDescription = "Tambah transaksi") } }
    ) { padding ->
        if (transactions.isEmpty()) {
            EmptyTransactions(Modifier.padding(padding).fillMaxSize())
        } else {
            LazyColumn(Modifier.padding(padding).fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(transactions) { item ->
                    Card(Modifier.fillMaxWidth()) {
                        ListItem(
                            headlineContent = { Text(item.title) },
                            supportingContent = { Text(item.subtitle) },
                            leadingContent = { Icon(Icons.AutoMirrored.Filled.ReceiptLong, contentDescription = null) },
                            trailingContent = { Text(item.amount, color = MaterialTheme.colorScheme.primary) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyTransactions(modifier: Modifier = Modifier) {
    Box(modifier.padding(24.dp), contentAlignment = androidx.compose.ui.Alignment.Center) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Icon(Icons.AutoMirrored.Filled.ReceiptLong, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(42.dp))
            Text("Belum ada transaksi", style = MaterialTheme.typography.titleMedium)
            Text("Pembelian token dan pembacaan meter akan muncul di sini.", style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun TransactionsScreenPreview() {
    TokenTrackTheme {
        TransactionsScreen(
            listOf(
                TransactionUiModel("Pembelian token", "27 Nov 2026 • Rp100.000 • 68,5 kWh", "+68,5 kWh", true),
                TransactionUiModel("Pembacaan meter", "25 Nov 2026 • Saldo 142,8 kWh", "142,8 kWh", false)
            )
        )
    }
}
