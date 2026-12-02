package com.abdul.tokentrack.feature

import android.Manifest
import android.app.Activity
import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import android.graphics.Color as AndroidColor
import android.content.Context
import android.content.pm.PackageManager
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.ImageProxy
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import androidx.core.view.WindowCompat
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.ExperimentalGetImage
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material3.IconButton
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.ui.draw.clip
import androidx.lifecycle.compose.LocalLifecycleOwner
import java.util.concurrent.Executors
import kotlinx.coroutines.delay
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.text.TextRecognition
import com.google.mlkit.vision.text.Text as MlKitText
import com.google.mlkit.vision.text.latin.TextRecognizerOptions
import com.abdul.tokentrack.R
import com.abdul.tokentrack.feature.ocr.MeterOcrParser
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DatePickerState
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.Button
import androidx.compose.material3.Switch
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.abdul.tokentrack.feature.dashboard.TokenTrackUiState
import com.abdul.tokentrack.feature.dashboard.TokenTrackViewModel
import com.abdul.tokentrack.feature.dashboard.TransactionRowUi
import com.abdul.tokentrack.feature.dashboard.MonthlyReportRowUi
import com.abdul.tokentrack.feature.settings.GoogleDriveBackupSection
import com.abdul.tokentrack.ui.theme.Navy
import com.abdul.tokentrack.ui.theme.PrimaryBlue
import com.abdul.tokentrack.ui.theme.SoftBlue
import com.abdul.tokentrack.ui.theme.SoftGreen
import com.abdul.tokentrack.ui.theme.TokenTrackTheme

private data class TabItem(val route: String, val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector)
private val tabs = listOf(
    TabItem("dashboard", "Beranda", Icons.Default.Home),
    TabItem("transactions", "Transaksi", Icons.AutoMirrored.Filled.ReceiptLong),
    TabItem("reports", "Laporan", Icons.Default.BarChart),
    TabItem("settings", "Pengaturan", Icons.Default.Settings)
)

@Composable
fun TokenTrackApp(viewModel: TokenTrackViewModel = hiltViewModel()) {
    val state by viewModel.uiState.collectAsState()
    var showBrandedSplash by remember { mutableStateOf(true) }
    val rootView = LocalView.current

    LaunchedEffect(Unit) {
        delay(1_300)
        showBrandedSplash = false
    }

    SideEffect {
        val window = (rootView.context as? Activity)?.window
        window?.statusBarColor = if (showBrandedSplash) AndroidColor.rgb(13, 59, 102) else AndroidColor.rgb(245, 248, 252)
        window?.navigationBarColor = if (showBrandedSplash) AndroidColor.rgb(13, 59, 102) else AndroidColor.rgb(245, 248, 252)
        window?.let {
            val controller = WindowCompat.getInsetsController(it, rootView)
            controller.isAppearanceLightStatusBars = !showBrandedSplash
            controller.isAppearanceLightNavigationBars = !showBrandedSplash
        }
    }

    if (showBrandedSplash) {
        TokenTrackBrandedSplash()
        return
    }
    val context = LocalContext.current
    var googleAccountName by remember {
        mutableStateOf(
            context.getSharedPreferences("user_preferences", Context.MODE_PRIVATE)
                .getString("google_account_name", null)
        )
    }
    val alertPreferences = remember {
        context.getSharedPreferences("alert_preferences", Context.MODE_PRIVATE)
    }
    var alertsEnabled by rememberSaveable {
        mutableStateOf(alertPreferences.getBoolean("enabled", true))
    }
    var lowBalanceThreshold by rememberSaveable {
        mutableStateOf(alertPreferences.getInt("low_balance_kwh", 20))
    }
    var lowDaysThreshold by rememberSaveable {
        mutableStateOf(alertPreferences.getInt("low_days", 7))
    }
    val navController = rememberNavController()
    var showPurchase by rememberSaveable { mutableStateOf(false) }
    var isFabExpanded by rememberSaveable { mutableStateOf(false) }
    var showReading by rememberSaveable { mutableStateOf(false) }
    var showMeterScanner by rememberSaveable { mutableStateOf(false) }
    var ocrCandidate by rememberSaveable { mutableStateOf<String?>(null) }
    var ocrRecognizedText by rememberSaveable { mutableStateOf<String?>(null) }
    var ocrStatusMessage by rememberSaveable { mutableStateOf<String?>(null) }
    var showSetup by rememberSaveable { mutableStateOf(false) }
    var showTariff by rememberSaveable { mutableStateOf(false) }
    var selectedRecord by remember { mutableStateOf<TransactionRowUi?>(null) }
    var showDeleteConfirm by rememberSaveable { mutableStateOf(false) }
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(state.requiresSetup) { showSetup = state.requiresSetup }
    LaunchedEffect(state.errorMessage, state.infoMessage) {
        val message = state.errorMessage ?: state.infoMessage
        if (message != null) {
            snackbarHostState.showSnackbar(message)
            viewModel.clearMessages()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            NavigationBar {
                val backStack by navController.currentBackStackEntryAsState()
                val current = backStack?.destination?.route
                tabs.forEach { tab ->
                    NavigationBarItem(
                        selected = current == tab.route,
                        onClick = {
                            navController.navigate(tab.route) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(tab.icon, contentDescription = tab.label) },
                        label = { Text(tab.label) }
                    )
                }
            }
        },
        floatingActionButton = {
            if (!state.requiresSetup) {
                Column(
                    horizontalAlignment = Alignment.End,
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    AnimatedVisibility(visible = isFabExpanded) {
                        Column(
                            horizontalAlignment = Alignment.End,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            androidx.compose.material3.ExtendedFloatingActionButton(
                                onClick = {
                                    isFabExpanded = false
                                    showMeterScanner = true
                                },
                                icon = { Icon(Icons.Default.CameraAlt, contentDescription = null) },
                                text = { Text("Scan meter") },
                                containerColor = Color.White,
                                contentColor = Navy
                            )
                            androidx.compose.material3.ExtendedFloatingActionButton(
                                onClick = {
                                    isFabExpanded = false
                                    showReading = true
                                },
                                icon = { Icon(Icons.Default.Edit, contentDescription = null) },
                                text = { Text("Input manual") },
                                containerColor = Color.White,
                                contentColor = Navy
                            )
                            androidx.compose.material3.ExtendedFloatingActionButton(
                                onClick = {
                                    isFabExpanded = false
                                    showPurchase = true
                                },
                                icon = { Icon(Icons.Default.Bolt, contentDescription = null) },
                                text = { Text("Beli token") },
                                containerColor = Color.White,
                                contentColor = Navy
                            )
                        }
                    }
                    FloatingActionButton(
                        onClick = { isFabExpanded = !isFabExpanded },
                        containerColor = PrimaryBlue,
                        contentColor = Color.White
                    ) {
                        Icon(
                            if (isFabExpanded) Icons.Default.Close else Icons.Default.Add,
                            contentDescription = if (isFabExpanded) "Tutup menu tambah" else "Buka menu tambah"
                        )
                    }
                }
            }
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            NavHost(
                navController = navController,
                startDestination = "dashboard",
                modifier = Modifier.fillMaxSize()
            ) {
            composable("dashboard") {
                DashboardContent(
                    state = state,
                    googleAccountName = googleAccountName,
                    onAddPurchase = { showPurchase = true },
                    onAddReading = { showReading = true },
                    onScanMeter = { showMeterScanner = true },
                    alertsEnabled = alertsEnabled,
                    lowBalanceThreshold = lowBalanceThreshold,
                    lowDaysThreshold = lowDaysThreshold
                )
            }
            composable("transactions") {
                TransactionsContent(
                    rows = state.transactions,
                    onEdit = { selectedRecord = it },
                    onDelete = { selectedRecord = it; showDeleteConfirm = true }
                )
            }
            composable("reports") { ReportsContent(state) }
            composable("settings") {
                SettingsContent(
                    state = state,
                    onEditTariff = { showTariff = true },
                    onGoogleAccountNameChanged = { name ->
                        googleAccountName = name
                        context.getSharedPreferences("user_preferences", Context.MODE_PRIVATE)
                            .edit().putString("google_account_name", name).apply()
                    },
                    alertsEnabled = alertsEnabled,
                    lowBalanceThreshold = lowBalanceThreshold,
                    lowDaysThreshold = lowDaysThreshold,
                    onAlertSettingsChanged = { enabled, kwh, days ->
                        alertsEnabled = enabled
                        lowBalanceThreshold = kwh
                        lowDaysThreshold = days
                        alertPreferences.edit()
                            .putBoolean("enabled", enabled)
                            .putInt("low_balance_kwh", kwh)
                            .putInt("low_days", days)
                            .apply()
                    }
                )
            }
            }
            AnimatedVisibility(
                visible = isFabExpanded,
                enter = fadeIn(tween(180)),
                exit = fadeOut(tween(140))
            ) {
                Box(
                    modifier = Modifier.fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.28f))
                        .clickable { isFabExpanded = false }
                )
            }
        }
    }

    if (showSetup) {
        SetupDialog(
            onSave = { name, balance, recordedAt ->
                viewModel.createMeterAndInitialBalance(name, balance, recordedAt)
                showSetup = false
            }
        )
    }
    if (showPurchase) {
        PurchaseDialog(
            onDismiss = { showPurchase = false },
            onSave = { amount, kwh, notes, purchaseDate ->
                viewModel.savePurchase(amount, kwh, notes, purchaseDate)
                showPurchase = false
            }
        )
    }
    if (showReading) {
        ReadingDialog(
            initialCandidate = ocrCandidate,
            recognizedText = ocrRecognizedText,
            initialMessage = ocrStatusMessage,
            onDismiss = {
                showReading = false
                ocrCandidate = null
                ocrRecognizedText = null
                ocrStatusMessage = null
            },
            onSave = { balance, recordedAt ->
                viewModel.saveReading(balance, recordedAt)
                showReading = false
            }
        )
    }
    if (showMeterScanner) {
        MeterCameraScannerDialog(
            onClose = { showMeterScanner = false },
            onResult = { candidate, text, message ->
                ocrCandidate = candidate
                ocrRecognizedText = text
                ocrStatusMessage = message
                showMeterScanner = false
                showReading = true
            }
        )
    }
    if (showTariff) {
        TariffDialog(
            onDismiss = { showTariff = false },
            onSave = { amount, effectiveFrom ->
                viewModel.saveTariff(amount, effectiveFrom)
                showTariff = false
            }
        )
    }
    selectedRecord?.let { record ->
        EditTransactionDialog(
            record = record,
            onDismiss = { selectedRecord = null },
            onSavePurchase = { amount, kwh, notes, date ->
                viewModel.editPurchaseRecord(record.recordId, amount, kwh, notes, date)
                selectedRecord = null
            },
            onSaveReading = { balance, date ->
                viewModel.editReadingRecord(record.recordId, balance, date)
                selectedRecord = null
            }
        )
    }
    if (showDeleteConfirm) {
        val record = selectedRecord
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false; selectedRecord = null },
            title = { Text("Hapus dari histori aktif?") },
            text = { Text("Data akan disembunyikan dari perhitungan aktif, tetapi tetap disimpan di database sebagai arsip. Dashboard dan laporan akan dihitung ulang.") },
            confirmButton = {
                TextButton(onClick = {
                    record?.let { viewModel.deleteRecord(it.recordId, it.isPurchase) }
                    showDeleteConfirm = false
                    selectedRecord = null
                }) { Text("Hapus") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false; selectedRecord = null }) { Text("Batal") }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun DashboardContent(
    state: TokenTrackUiState,
    googleAccountName: String?,
    onAddPurchase: () -> Unit,
    onAddReading: () -> Unit,
    onScanMeter: () -> Unit,
    alertsEnabled: Boolean,
    lowBalanceThreshold: Int,
    lowDaysThreshold: Int
) {
    Scaffold(
        topBar = {
            TopAppBar(title = {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        "Halo, ${googleAccountName ?: state.meterName} 👋",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        "Pantau energi, kendalikan penggunaan.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            })
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        LazyColumn(
            modifier = Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(start = 18.dp, top = 10.dp, end = 18.dp, bottom = 112.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item { BalanceHero(state) }
            if (alertsEnabled && shouldShowLowBalanceAlert(state, lowBalanceThreshold, lowDaysThreshold)) {
                item { LowBalanceAlertCard(state) }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    MetricCard(
                        "Pemakaian bulan ini",
                        state.monthlyUsage,
                        SoftBlue,
                        Modifier.weight(1f)
                    )
                    MetricCard(
                        "Rata-rata harian",
                        state.averageDaily,
                        SoftGreen,
                        Modifier.weight(1f)
                    )
                }
            }
            item { DashboardTrendCard(state.reportBars, state.reportCostBars) }
            item {
                Text(
                    "Aksi cepat",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    QuickActionCard("Beli token", Icons.Default.Bolt, Modifier.weight(1f), onAddPurchase)
                    QuickActionCard("Scan meter", Icons.Default.CameraAlt, Modifier.weight(1f), onScanMeter)
                    QuickActionCard("Input manual", Icons.Default.Edit, Modifier.weight(1f), onAddReading)
                }
            }
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Transaksi terbaru",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        "4 terakhir",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            if (state.transactions.isEmpty()) {
                item {
                    Text("Belum ada transaksi. Mulai dengan mencatat pembelian token atau pembacaan meter.")
                }
            } else {
                items(state.transactions.take(4), key = { it.recordId }) { TransactionCard(it) }
            }
        }
    }
}


@Preview(showBackground = true, backgroundColor = 0xFFF5F8FC, heightDp = 900)
@Composable
private fun DashboardOverviewPreview() {
    TokenTrackTheme {
        DashboardContent(
            state = TokenTrackUiState(
                meterName = "Rumah",
                actualBalance = "42.50 kWh",
                projectedBalance = "38.75 kWh",
                averageDaily = "2.35 kWh/hari",
                remainingDays = "16.5 hari",
                monthlyUsage = "68.40 kWh",
                estimatedValue = "Rp55.990",
                reportBars = listOf(
                    "Jun" to 61f,
                    "Jul" to 72f,
                    "Agu" to 58f,
                    "Sep" to 66f,
                    "Okt" to 74f,
                    "Nov" to 68f
                ),
                reportCostBars = listOf(
                    "Jun" to 88_000f,
                    "Jul" to 104_000f,
                    "Agu" to 96_000f,
                    "Sep" to 112_000f,
                    "Okt" to 119_000f,
                    "Nov" to 102_000f
                )
            ),
            googleAccountName = "Aira",
            onAddPurchase = {},
            onAddReading = {},
            onScanMeter = {},
            alertsEnabled = true,
            lowBalanceThreshold = 20,
            lowDaysThreshold = 7
        )
    }
}


@Composable
private fun QuickActionCard(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier,
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFEAF3FC))
    ) {
        Column(
            Modifier.fillMaxWidth().heightIn(min = 96.dp).padding(vertical = 13.dp, horizontal = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            Box(
                Modifier.size(38.dp).clip(CircleShape).background(Color.White),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = PrimaryBlue, modifier = Modifier.size(21.dp))
            }
            Text(
                title,
                style = MaterialTheme.typography.labelSmall,
                color = Navy,
                maxLines = 2,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}

@Composable
private fun BalanceHero(state: TokenTrackUiState) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(26.dp),
        colors = CardDefaults.cardColors(containerColor = Navy)
    ) {
        Column(
            Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                    Text(
                        "ESTIMASI SALDO SEKARANG",
                        color = Color(0xFFC7D5E8),
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        "Berdasarkan catatan meter terakhir",
                        color = Color(0xFF9FB4CE),
                        style = MaterialTheme.typography.labelSmall
                    )
                }
                Box(
                    Modifier.size(42.dp).clip(CircleShape).background(Color(0x22FFD166)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Bolt,
                        contentDescription = null,
                        tint = Color(0xFFFFD166),
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
            Text(
                state.projectedBalance,
                color = Color.White,
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    Icons.Default.BarChart,
                    contentDescription = null,
                    tint = Color(0xFF9FB4CE),
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    "Saldo aktual terakhir: ${state.actualBalance}",
                    color = Color(0xFFC7D5E8),
                    style = MaterialTheme.typography.bodySmall
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                BalanceDetail(
                    title = "Estimasi sisa hari",
                    value = state.remainingDays,
                    modifier = Modifier.weight(1f)
                )
                BalanceDetail(
                    title = "Estimasi nilai energi",
                    value = state.estimatedValue,
                    modifier = Modifier.weight(1f)
                )
            }
            Text(
                "Nilai dan sisa hari merupakan estimasi, bukan saldo uang tunai.",
                color = Color(0xFF9FB4CE),
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}

@Composable
private fun BalanceDetail(
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.09f))
            .padding(horizontal = 12.dp, vertical = 11.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Text(title, color = Color(0xFFC7D5E8), style = MaterialTheme.typography.labelSmall)
        Text(
            value,
            color = Color.White,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1
        )
    }
}

@Composable
private fun DashboardTrendCard(
    usageData: List<Pair<String, Float>>,
    costData: List<Pair<String, Float>>
) {
    var showCost by rememberSaveable { mutableStateOf(false) }
    val chartData = if (showCost) costData else usageData
    val hasChartData = chartData.any { it.second > 0f }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        "Tren pemakaian",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        if (showCost) "Estimasi biaya per bulan" else "Pemakaian energi per bulan",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Icon(
                    Icons.Default.BarChart,
                    contentDescription = null,
                    tint = PrimaryBlue
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                androidx.compose.material3.FilterChip(
                    selected = !showCost,
                    onClick = { showCost = false },
                    label = { Text("Pemakaian (kWh)") }
                )
                androidx.compose.material3.FilterChip(
                    selected = showCost,
                    onClick = { showCost = true },
                    label = { Text("Estimasi biaya (Rp)") }
                )
            }
            if (!hasChartData) {
                Text(
                    if (showCost) {
                        "Belum ada estimasi biaya. Pastikan data pembacaan meter dan tarif listrik sudah tersedia."
                    } else {
                        "Catat pembacaan meter secara berkala untuk melihat tren pemakaian."
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                MonthlyUsageChart(
                    data = chartData,
                    valueFormatter = { value ->
                        if (showCost) {
                            if (value < 0f) "—" else formatCompactRupiah(value.toLong())
                        } else {
                            String.format(java.util.Locale.forLanguageTag("id-ID"), "%.1f", value)
                        }
                    },
                    showNegativeAsZero = showCost
                )
                if (showCost && chartData.any { it.second < 0f }) {
                    Text(
                        "— berarti tarif belum tersedia untuk periode tersebut.",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

private fun formatCompactRupiah(amount: Long): String {
    return when {
        amount >= 1_000_000_000L -> "Rp" + String.format(
            java.util.Locale.forLanguageTag("id-ID"), "%.1f M", amount / 1_000_000_000.0
        )
        amount >= 1_000_000L -> "Rp" + String.format(
            java.util.Locale.forLanguageTag("id-ID"), "%.1f jt", amount / 1_000_000.0
        )
        amount >= 1_000L -> "Rp" + String.format(
            java.util.Locale.forLanguageTag("id-ID"), "%.0f rb", amount / 1_000.0
        )
        else -> "Rp$amount"
    }
}

@Composable
private fun ReportSummaryCard(
    title: String,
    value: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: Color,
    containerColor: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.heightIn(min = 112.dp),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor)
    ) {
        Row(
            Modifier.fillMaxWidth().padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                Modifier.size(42.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.72f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(23.dp))
            }
            Column(
                Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    title,
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2
                )
                Text(
                    value,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 3
                )
                Text(
                    subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2
                )
            }
        }
    }
}


@Composable
private fun MetricCard(title: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Card(modifier, colors = CardDefaults.cardColors(containerColor = color), shape = RoundedCornerShape(18.dp)) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(7.dp)) {
            Text(title, style = MaterialTheme.typography.labelMedium)
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        }
    }
}


@Composable
private fun TransactionCard(
    row: TransactionRowUi,
    isExpanded: Boolean = false,
    onCardClick: (() -> Unit)? = null,
    onEdit: (() -> Unit)? = null,
    onDelete: (() -> Unit)? = null
) {
    val canShowActions = !row.isInitialBalance && onEdit != null && onDelete != null

    Card(
        modifier = Modifier.fillMaxWidth(),
        onClick = { if (canShowActions) onCardClick?.invoke() },
        enabled = canShowActions || onCardClick == null
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text(row.title, fontWeight = FontWeight.SemiBold)
                    Text(row.subtitle, style = MaterialTheme.typography.bodySmall)
                }
                Text(row.amount, color = PrimaryBlue, fontWeight = FontWeight.SemiBold)
            }

            if (canShowActions) {
                AnimatedVisibility(
                    visible = isExpanded,
                    enter = fadeIn(tween(160)) + slideInVertically(tween(160)) { -it / 3 },
                    exit = fadeOut(tween(120)) + slideOutVertically(tween(120)) { -it / 3 }
                ) {
                    Row(
                        Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = { onEdit.invoke() }) {
                            Icon(Icons.Default.Edit, contentDescription = null)
                            Text(" Edit")
                        }
                        TextButton(onClick = { onDelete.invoke() }) {
                            Icon(
                                Icons.Default.DeleteOutline,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.error
                            )
                            Text(" Hapus", color = MaterialTheme.colorScheme.error)
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TransactionsContent(
    rows: List<TransactionRowUi>,
    onEdit: (TransactionRowUi) -> Unit,
    onDelete: (TransactionRowUi) -> Unit
) {
    var expandedRecordId by rememberSaveable { mutableStateOf<String?>(null) }

    Scaffold(topBar = { TopAppBar(title = { Text("Transaksi") }) }) { padding ->
        if (rows.isEmpty()) {
            Column(Modifier.fillMaxSize().padding(padding).padding(24.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.AutoMirrored.Filled.ReceiptLong, contentDescription = null, tint = PrimaryBlue)
                Text("Belum ada transaksi", style = MaterialTheme.typography.titleMedium)
                Text("Pembelian token dan pembacaan meter akan tampil di sini.")
            }
        } else {
            LazyColumn(Modifier.fillMaxSize().padding(padding).padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                items(rows, key = { it.recordId }) { row ->
                    TransactionCard(
                        row = row,
                        isExpanded = expandedRecordId == row.recordId,
                        onCardClick = {
                            expandedRecordId = if (expandedRecordId == row.recordId) null else row.recordId
                        },
                        onEdit = { onEdit(row) },
                        onDelete = { onDelete(row) }
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ReportsContent(state: TokenTrackUiState) {
    var selectedPeriod by rememberSaveable { mutableStateOf("6") }
    var selectedYear by rememberSaveable { mutableStateOf(java.time.LocalDate.now().year) }
    var yearMenuExpanded by remember { mutableStateOf(false) }
    var showCost by rememberSaveable { mutableStateOf(false) }

    val years = state.monthlyReports.mapNotNull { report ->
        if (report.monthStartEpochMillis <= 0L) null
        else java.time.Instant.ofEpochMilli(report.monthStartEpochMillis)
            .atZone(java.time.ZoneId.systemDefault()).year
    }.distinct().sortedDescending()
    val effectiveYear = selectedYear.takeIf { it in years } ?: years.firstOrNull() ?: selectedYear
    val filteredReports = when (selectedPeriod) {
        "6" -> state.monthlyReports.take(6)
        "12" -> state.monthlyReports.take(12)
        "year" -> state.monthlyReports.filter { report ->
            report.monthStartEpochMillis > 0L &&
                java.time.Instant.ofEpochMilli(report.monthStartEpochMillis)
                    .atZone(java.time.ZoneId.systemDefault()).year == effectiveYear
        }
        else -> state.monthlyReports
    }
    val totalUsageMilli = filteredReports.filter { it.hasUsageData }.sumOf { it.usageMilliKwh }
    val hasAnyUsage = filteredReports.any { it.hasUsageData }
    val hasMissingTariff = filteredReports.any { it.hasUsageData && it.estimatedCostRupiah == null }
    val totalCost = filteredReports.filter { it.hasUsageData }.sumOf { it.estimatedCostRupiah ?: 0L }
    val totalCostLabel = when {
        !hasAnyUsage -> "Belum ada data"
        hasMissingTariff -> "Tarif belum tersedia"
        else -> formatReportRupiah(totalCost)
    }
    val totalElapsedMillis = filteredReports.sumOf { it.elapsedMillis }
    val averageDailyLabel = if (hasAnyUsage && totalElapsedMillis > 0L) {
        val average = totalUsageMilli.toDouble() / 1000.0 /
            (totalElapsedMillis.toDouble() / 86_400_000.0)
        String.format(java.util.Locale.forLanguageTag("id-ID"), "%.2f kWh/hari", average)
    } else "Belum cukup data"

    val previousReports = when (selectedPeriod) {
        "6" -> state.monthlyReports.drop(6).take(6)
        "12" -> state.monthlyReports.drop(12).take(12)
        "year" -> state.monthlyReports.filter { report ->
            report.monthStartEpochMillis > 0L &&
                java.time.Instant.ofEpochMilli(report.monthStartEpochMillis)
                    .atZone(java.time.ZoneId.systemDefault()).year == effectiveYear - 1
        }
        else -> emptyList()
    }
    val previousUsage = previousReports.filter { it.hasUsageData }.sumOf { it.usageMilliKwh }
    val comparisonLabel = when {
        selectedPeriod == "all" -> "Perbandingan tidak tersedia untuk semua histori"
        previousReports.size < filteredReports.size || previousUsage <= 0L ->
            "Data periode sebelumnya belum cukup untuk perbandingan yang setara"
        else -> {
            val changePercent = (totalUsageMilli - previousUsage).toDouble() /
                previousUsage.toDouble() * 100.0
            val direction = when {
                changePercent > 0.05 -> "Naik"
                changePercent < -0.05 -> "Turun"
                else -> "Stabil"
            }
            val formatted = String.format(
                java.util.Locale.forLanguageTag("id-ID"), "%.1f%%",
                kotlin.math.abs(changePercent)
            )
            "$direction $formatted dibanding periode sebelumnya"
        }
    }
    val comparisonHeadline = when {
        comparisonLabel.startsWith("Naik ") -> comparisonLabel.substringBefore(" dibanding")
        comparisonLabel.startsWith("Turun ") -> comparisonLabel.substringBefore(" dibanding")
        comparisonLabel.startsWith("Stabil ") -> comparisonLabel.substringBefore(" dibanding")
        selectedPeriod == "all" -> "Tidak tersedia"
        else -> "Data belum cukup"
    }
    val chartReports = filteredReports.asReversed().let {
        if (selectedPeriod == "all") it.takeLast(12) else it
    }
    val chartData = chartReports.map { report ->
        val date = java.time.Instant.ofEpochMilli(report.monthStartEpochMillis)
            .atZone(java.time.ZoneId.systemDefault()).toLocalDate()
        val monthLabel = date.month.getDisplayName(
            java.time.format.TextStyle.SHORT,
            java.util.Locale.forLanguageTag("id-ID")
        )
        val label = if (selectedPeriod == "all") "$monthLabel '${date.year.toString().takeLast(2)}" else monthLabel
        val value = if (showCost) {
            report.estimatedCostRupiah?.toFloat() ?: -1f
        } else report.usageMilliKwh / 1000f
        label to value
    }

    Scaffold(topBar = { TopAppBar(title = { Text("Laporan") }) }) { padding ->
        Column(
            Modifier.fillMaxSize().padding(padding).verticalScroll(androidx.compose.foundation.rememberScrollState()).padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("Periode laporan", style = MaterialTheme.typography.titleMedium)
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                androidx.compose.material3.FilterChip(
                    selected = selectedPeriod == "6",
                    onClick = { selectedPeriod = "6" },
                    label = { Text("6 bulan") }
                )
                androidx.compose.material3.FilterChip(
                    selected = selectedPeriod == "12",
                    onClick = { selectedPeriod = "12" },
                    label = { Text("12 bulan") }
                )
                androidx.compose.material3.FilterChip(
                    selected = selectedPeriod == "year",
                    onClick = { selectedPeriod = "year" },
                    label = { Text("Per tahun") }
                )
            }
            androidx.compose.material3.FilterChip(
                selected = selectedPeriod == "all",
                onClick = { selectedPeriod = "all" },
                label = { Text("Semua data") }
            )
            if (selectedPeriod == "year" && years.isNotEmpty()) {
                Box {
                    TextButton(onClick = { yearMenuExpanded = true }) {
                        Text("Tahun $effectiveYear")
                    }
                    androidx.compose.material3.DropdownMenu(
                        expanded = yearMenuExpanded,
                        onDismissRequest = { yearMenuExpanded = false }
                    ) {
                        years.forEach { year ->
                            androidx.compose.material3.DropdownMenuItem(
                                text = { Text(year.toString()) },
                                onClick = {
                                    selectedYear = year
                                    yearMenuExpanded = false
                                }
                            )
                        }
                    }
                }
            }

            Text(
                when (selectedPeriod) {
                    "6" -> "Ringkasan 6 bulan terakhir"
                    "12" -> "Ringkasan 12 bulan terakhir"
                    "year" -> "Ringkasan tahun $effectiveYear"
                    else -> "Ringkasan seluruh histori"
                },
                style = MaterialTheme.typography.titleLarge
            )
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ReportSummaryCard(
                    title = "Total pemakaian",
                    value = if (hasAnyUsage) "${formatReportKwh(totalUsageMilli)} kWh" else "Belum ada data",
                    subtitle = "Pada periode terpilih",
                    icon = Icons.Default.Bolt,
                    iconTint = PrimaryBlue,
                    containerColor = SoftBlue,
                    modifier = Modifier.weight(1f)
                )
                ReportSummaryCard(
                    title = "Estimasi biaya",
                    value = totalCostLabel,
                    subtitle = "Pada periode terpilih",
                    icon = Icons.AutoMirrored.Filled.ReceiptLong,
                    iconTint = Color(0xFF168A58),
                    containerColor = SoftGreen,
                    modifier = Modifier.weight(1f)
                )
            }
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ReportSummaryCard(
                    title = "Rata-rata harian",
                    value = averageDailyLabel,
                    subtitle = "Pemakaian per hari",
                    icon = Icons.Default.BarChart,
                    iconTint = PrimaryBlue,
                    containerColor = SoftBlue,
                    modifier = Modifier.weight(1f)
                )
                ReportSummaryCard(
                    title = "Perbandingan",
                    value = comparisonHeadline,
                    subtitle = if (comparisonHeadline == "Tidak tersedia" || comparisonHeadline == "Data belum cukup") {
                        "Periode pembanding belum tersedia"
                    } else {
                        "Dibanding periode sebelumnya"
                    },
                    icon = Icons.Default.TrendingUp,
                    iconTint = Color(0xFF875BC0),
                    containerColor = Color(0xFFF1EAFB),
                    modifier = Modifier.weight(1f)
                )
            }
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    if (selectedPeriod == "all") "Tren bulanan (12 bulan terbaru)" else "Tren bulanan",
                    style = MaterialTheme.typography.titleMedium
                )
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    androidx.compose.material3.FilterChip(
                        selected = !showCost,
                        onClick = { showCost = false },
                        label = { Text("kWh") }
                    )
                    androidx.compose.material3.FilterChip(
                        selected = showCost,
                        onClick = { showCost = true },
                        label = { Text("Rp") }
                    )
                }
            }
            if (chartData.isNotEmpty()) {
                MonthlyUsageChart(
                    data = chartData,
                    valueFormatter = { value ->
                        if (showCost) formatCompactRupiah(value.toLong())
                        else String.format(java.util.Locale.forLanguageTag("id-ID"), "%.1f", value)
                    },
                    showNegativeAsZero = showCost
                )
            } else {
                Text("Belum ada data untuk periode ini.")
            }

            Text(
                "Rincian laporan bulanan (${filteredReports.size} bulan)",
                style = MaterialTheme.typography.titleMedium
            )
            if (filteredReports.isEmpty()) {
                Text("Belum ada data laporan.")
            } else {
                filteredReports.forEach { MonthlyReportCard(it) }
            }
            Text(
                "Pemakaian dihitung dari selisih pembacaan meter dan pembelian token dalam interval. Interval dimasukkan ke bulan berdasarkan tanggal pembacaan penutup. Untuk Semua data, grafik menampilkan 12 bulan terbaru dan daftar menampilkan seluruh histori.",
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

private fun formatReportKwh(milliKwh: Long): String =
    java.math.BigDecimal(milliKwh).divide(java.math.BigDecimal(1000))
        .stripTrailingZeros().toPlainString()

private fun formatReportRupiah(amount: Long): String =
    "Rp" + java.text.NumberFormat.getIntegerInstance(
        java.util.Locale.forLanguageTag("id-ID")
    ).format(amount)


@Composable
private fun MonthlyReportCard(report: MonthlyReportRowUi) {
    Card(Modifier.fillMaxWidth()) {
        Column(
            Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Text(report.monthLabel, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold)
            Text("Pemakaian: ${report.usageKwh}", style = MaterialTheme.typography.bodyMedium)
            Text("Estimasi biaya: ${report.estimatedCost}", style = MaterialTheme.typography.bodyMedium)
            Text(report.periodLabel, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SettingsContent(
    state: TokenTrackUiState,
    onEditTariff: () -> Unit,
    onGoogleAccountNameChanged: (String) -> Unit,
    alertsEnabled: Boolean,
    lowBalanceThreshold: Int,
    lowDaysThreshold: Int,
    onAlertSettingsChanged: (Boolean, Int, Int) -> Unit
) {
    Scaffold(topBar = { TopAppBar(title = { Text("Pengaturan") }) }) { padding ->
        Column(Modifier.fillMaxSize().padding(padding).padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Text("Meter aktif", style = MaterialTheme.typography.titleMedium)
            Text(state.meterName)
            LowBalanceAlertSettingsCard(
                enabled = alertsEnabled,
                balanceThreshold = lowBalanceThreshold,
                daysThreshold = lowDaysThreshold,
                onChanged = onAlertSettingsChanged
            )
            Card(Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Tarif listrik", style = MaterialTheme.typography.titleMedium)
                    Text(state.tariffPerKwh)
                    Button(onClick = onEditTariff) { Text("Atur tarif") }
                }
            }
            Text("Penyimpanan lokal: aktif (offline)", style = MaterialTheme.typography.bodyMedium)
            GoogleDriveBackupSection(onGoogleAccountNameChanged = onGoogleAccountNameChanged)
        }
    }
}


@Composable
private fun MonthlyUsageChart(
    data: List<Pair<String, Float>>,
    valueFormatter: (Float) -> String = {
        String.format(java.util.Locale.forLanguageTag("id-ID"), "%.1f", it)
    },
    showNegativeAsZero: Boolean = false
) {
    if (data.isEmpty()) {
        Text("Belum ada data pemakaian.")
        return
    }
    val maxValue = (data.maxOfOrNull { it.second.coerceAtLeast(0f) } ?: 0f).coerceAtLeast(1f)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Canvas(Modifier.fillMaxWidth().height(150.dp)) {
            val slot = size.width / data.size
            val barWidth = slot * 0.48f
            data.forEachIndexed { index, item ->
                val safeValue = item.second.coerceAtLeast(0f)
                val barHeight = (safeValue / maxValue) * size.height * 0.82f
                val left = slot * index + (slot - barWidth) / 2f
                drawRoundRect(
                    color = PrimaryBlue,
                    topLeft = Offset(left, size.height - barHeight),
                    size = androidx.compose.ui.geometry.Size(barWidth, barHeight),
                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(10f, 10f)
                )
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            data.forEach { (label, value) ->
                Column(
                    modifier = Modifier.weight(1f),
                    horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally
                ) {
                    Text(label, style = MaterialTheme.typography.labelSmall)
                    Text(
                        if (showNegativeAsZero && value < 0f) "—" else valueFormatter(value),
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun TariffDialog(onDismiss: () -> Unit, onSave: (String, Long) -> Unit) {
    var amount by rememberSaveable { mutableStateOf("") }
    val todayUtc = java.time.LocalDate.now().atStartOfDay(java.time.ZoneOffset.UTC)
        .toInstant().toEpochMilli()
    var effectiveDate by rememberSaveable { mutableStateOf(todayUtc) }
    var showDatePicker by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Atur tarif listrik") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it.filter { c -> c.isDigit() || c == '.' || c == ',' } },
                    label = { Text("Tarif (Rp/kWh)") },
                    placeholder = { Text("Contoh: 1444,70") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )
                DatePickerField("Berlaku mulai", effectiveDate) { showDatePicker = true }
                Text(
                    "Tarif digunakan untuk estimasi biaya interval berdasarkan tanggal pembacaan penutup.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        },
        confirmButton = {
            Button(onClick = { onSave(amount, effectiveDate) }, enabled = amount.isNotBlank()) {
                Text("Simpan")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
    if (showDatePicker) {
        TokenTrackDatePickerDialog(
            initialDateMillis = effectiveDate,
            onDismiss = { showDatePicker = false },
            onDateSelected = { effectiveDate = it; showDatePicker = false }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SetupDialog(onSave: (String, String, Long) -> Unit) {
    var name by rememberSaveable { mutableStateOf("Rumah") }
    var balance by rememberSaveable { mutableStateOf("") }
    val todayUtc = java.time.LocalDate.now()
        .atStartOfDay(java.time.ZoneOffset.UTC).toInstant().toEpochMilli()
    var recordedAt by rememberSaveable { mutableStateOf(todayUtc) }
    var showDatePicker by remember { mutableStateOf(false) }
    AlertDialog(
        onDismissRequest = {},
        title = { Text("Atur meter listrik") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Masukkan nama meter, saldo kWh, dan tanggal saldo tersebut dicatat.")
                OutlinedTextField(name, { name = it }, label = { Text("Nama meter") }, singleLine = true)
                OutlinedTextField(balance, { balance = it }, label = { Text("Saldo awal (kWh)") }, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), singleLine = true)
                DatePickerField("Tanggal saldo awal", recordedAt) { showDatePicker = true }
            }
        },
        confirmButton = { Button(onClick = { onSave(name, balance, recordedAt) }, enabled = name.isNotBlank() && balance.isNotBlank()) { Text("Simpan") } }
    )
    if (showDatePicker) {
        TokenTrackDatePickerDialog(
            initialDateMillis = recordedAt,
            onDismiss = { showDatePicker = false },
            onDateSelected = { recordedAt = it; showDatePicker = false }
        )
    }
}

@Composable
@Preview(showBackground = true, backgroundColor = 0xFFF3F5F8)
private fun NativeFabMenuPreview() {
    TokenTrackTheme {
        var expanded by rememberSaveable { mutableStateOf(true) }
        Box(
            modifier = Modifier.fillMaxWidth().height(320.dp).background(Color(0xFFF3F5F8)),
            contentAlignment = Alignment.BottomEnd
        ) {
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (expanded) {
                    Column(
                        horizontalAlignment = Alignment.End,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        androidx.compose.material3.ExtendedFloatingActionButton(
                            onClick = { expanded = false },
                            icon = { Icon(Icons.Default.CameraAlt, contentDescription = null) },
                            text = { Text("Scan meter") },
                            containerColor = Color.White,
                            contentColor = Navy
                        )
                        androidx.compose.material3.ExtendedFloatingActionButton(
                            onClick = { expanded = false },
                            icon = { Icon(Icons.Default.Edit, contentDescription = null) },
                            text = { Text("Input manual") },
                            containerColor = Color.White,
                            contentColor = Navy
                        )
                        androidx.compose.material3.ExtendedFloatingActionButton(
                            onClick = { expanded = false },
                            icon = { Icon(Icons.Default.Bolt, contentDescription = null) },
                            text = { Text("Beli token") },
                            containerColor = Color.White,
                            contentColor = Navy
                        )
                    }
                }
                FloatingActionButton(
                    onClick = { expanded = !expanded },
                    containerColor = PrimaryBlue,
                    contentColor = Color.White
                ) {
                    Icon(if (expanded) Icons.Default.Close else Icons.Default.Add, contentDescription = null)
                }
            }
        }
    }
}

@Composable
private fun FabAction(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, onClick: () -> Unit) {
    androidx.compose.material3.ExtendedFloatingActionButton(
        onClick = onClick,
        icon = { Icon(icon, contentDescription = null) },
        text = { Text(label) },
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.primary,
        elevation = androidx.compose.material3.FloatingActionButtonDefaults.elevation(defaultElevation = 4.dp)
    )
}


@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun PurchaseDialog(
    onDismiss: () -> Unit,
    onSave: (String, String, String, Long) -> Unit
) {
    var amount by rememberSaveable { mutableStateOf("") }
    var kwh by rememberSaveable { mutableStateOf("") }
    var notes by rememberSaveable { mutableStateOf("") }

    val todayUtc = java.time.LocalDate.now()
        .atStartOfDay(java.time.ZoneOffset.UTC).toInstant().toEpochMilli()
    var purchaseDate by rememberSaveable { mutableStateOf(todayUtc) }
    var showPurchaseDatePicker by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Catat pembelian token") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = formatRupiahInput(amount),
                    onValueChange = { amount = it.filter(Char::isDigit) },
                    label = { Text("Nominal pembelian (Rp)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    prefix = { Text("Rp ") }
                )
                OutlinedTextField(
                    value = kwh,
                    onValueChange = { kwh = it },
                    label = { Text("kWh diterima") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )
                DatePickerField(
                    label = "Tanggal pembelian",
                    selectedDateMillis = purchaseDate,
                    onClick = { showPurchaseDatePicker = true }
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text("Catatan / promo (opsional)") },
                    singleLine = true
                )
                Text(
                    "Tanggal pembelian digunakan untuk perhitungan kWh dalam interval. Tanggal pencatatan menunjukkan kapan transaksi dimasukkan ke aplikasi.",
                    style = MaterialTheme.typography.bodySmall
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(amount, kwh, notes, purchaseDate) },
                enabled = amount.isNotBlank() && kwh.isNotBlank()
            ) { Text("Simpan") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )

    if (showPurchaseDatePicker) {
        TokenTrackDatePickerDialog(
            initialDateMillis = purchaseDate,
            onDismiss = { showPurchaseDatePicker = false },
            onDateSelected = {
                purchaseDate = it
                showPurchaseDatePicker = false
            }
        )
    }
}


@Composable
private fun EditTransactionDialog(
    record: TransactionRowUi,
    onDismiss: () -> Unit,
    onSavePurchase: (String, String, String, Long) -> Unit,
    onSaveReading: (String, Long) -> Unit
) {
    var amount by rememberSaveable(record.recordId) { mutableStateOf(record.rawAmountRupiah) }
    var kwh by rememberSaveable(record.recordId) { mutableStateOf(record.rawKwh) }
    var notes by rememberSaveable(record.recordId) { mutableStateOf(record.rawNotes) }
    var date by rememberSaveable(record.recordId) { mutableStateOf(record.sortTimestamp) }
    var showPicker by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (record.isPurchase) "Edit pembelian token" else "Edit pembacaan meter") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                if (record.isPurchase) {
                    OutlinedTextField(
                        value = formatRupiahInput(amount),
                        onValueChange = { amount = it.filter(Char::isDigit) },
                        label = { Text("Nominal pembelian (Rp)") },
                        prefix = { Text("Rp ") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true
                    )
                    OutlinedTextField(
                        value = kwh,
                        onValueChange = { kwh = it },
                        label = { Text("kWh diterima") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true
                    )
                    DatePickerField("Tanggal pembelian", date) { showPicker = true }
                    OutlinedTextField(
                        value = notes,
                        onValueChange = { notes = it },
                        label = { Text("Catatan / promo") },
                        singleLine = true
                    )
                    Text("Isi nilai nominal, kWh, dan catatan baru sebelum menyimpan.", style = MaterialTheme.typography.bodySmall)
                } else {
                    OutlinedTextField(
                        value = kwh,
                        onValueChange = { kwh = it },
                        label = { Text("Saldo meter (kWh)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true
                    )
                    DatePickerField("Tanggal pencatatan", date) { showPicker = true }
                    Text("Saldo awal tidak ditampilkan pada daftar transaksi yang dapat diedit/hapus.", style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                if (record.isPurchase) onSavePurchase(amount, kwh, notes, date)
                else onSaveReading(kwh, date)
            }, enabled = if (record.isPurchase) amount.isNotBlank() && kwh.isNotBlank() else kwh.isNotBlank()) {
                Text("Simpan perubahan")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
    if (showPicker) {
        TokenTrackDatePickerDialog(
            initialDateMillis = date,
            onDismiss = { showPicker = false },
            onDateSelected = { date = it; showPicker = false }
        )
    }
}

@Composable
private fun DatePickerField(
    label: String,
    selectedDateMillis: Long,
    onClick: () -> Unit
) {
    val dateText = java.time.Instant.ofEpochMilli(selectedDateMillis)
        .atZone(java.time.ZoneOffset.UTC)
        .toLocalDate()
        .format(java.time.format.DateTimeFormatter.ofPattern("dd MMMM yyyy", java.util.Locale.forLanguageTag("id-ID")))

    OutlinedTextField(
        value = dateText,
        onValueChange = {},
        readOnly = true,
        label = { Text(label) },
        trailingIcon = {
            TextButton(onClick = onClick) { Text("Pilih") }
        },
        modifier = Modifier.fillMaxWidth()
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TokenTrackDatePickerDialog(
    initialDateMillis: Long,
    onDismiss: () -> Unit,
    onDateSelected: (Long) -> Unit
) {
    val pickerState = rememberDatePickerState(initialSelectedDateMillis = initialDateMillis)
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    pickerState.selectedDateMillis?.let(onDateSelected)
                }
            ) { Text("Pilih") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    ) {
        DatePicker(state = pickerState)
    }
}





/**
 * Crop the captured image to the central yellow guide area.
 *
 * CameraX PreviewView uses FILL_CENTER. On a portrait phone, a 4:3 camera
 * frame is center-cropped horizontally to fill the narrow preview. Therefore
 * the visible guide corresponds to roughly half of the full rotated sensor
 * width and about 14% of its height.
 */
@androidx.camera.core.ExperimentalGetImage
private fun cropToMeterGuide(imageProxy: ImageProxy): android.graphics.Bitmap {
    val source = imageProxy.toBitmap()
    val rotation = imageProxy.imageInfo.rotationDegrees

    val upright = if (rotation == 0) {
        source
    } else {
        val matrix = android.graphics.Matrix().apply { postRotate(rotation.toFloat()) }
        android.graphics.Bitmap.createBitmap(
            source, 0, 0, source.width, source.height, matrix, true
        ).also {
            if (it !== source) source.recycle()
        }
    }

    // Approximate the centered yellow frame in the CameraX FILL_CENTER preview.
    // Width: 50% of the sensor image; height: 14% of the upright image.
    val cropWidth = (upright.width * 0.50f).toInt().coerceAtLeast(1)
    val cropHeight = (upright.height * 0.14f).toInt().coerceAtLeast(1)
    val left = ((upright.width - cropWidth) / 2).coerceAtLeast(0)
    val top = ((upright.height - cropHeight) / 2).coerceAtLeast(0)

    val cropped = android.graphics.Bitmap.createBitmap(
        upright, left, top, cropWidth, cropHeight
    )
    if (cropped !== upright) upright.recycle()
    return cropped
}

@Composable
private fun MeterCameraScannerDialog(
    onClose: () -> Unit,
    onResult: (String?, String, String) -> Unit
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    var hasPermission by remember {
        mutableStateOf(ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED)
    }
    var isCapturing by remember { mutableStateOf(false) }
    var flashEnabled by remember { mutableStateOf(false) }
    var cameraError by remember { mutableStateOf<String?>(null) }
    val imageCapture = remember {
        ImageCapture.Builder().setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY).build()
    }
    val executor = remember(hasPermission) { Executors.newSingleThreadExecutor() }
    val previewView = remember {
        PreviewView(context).apply {
            scaleType = PreviewView.ScaleType.FILL_CENTER
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
        }
    }
    val permissionLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) {
        hasPermission = it
        if (!it) cameraError = "Izin kamera diperlukan untuk scan meter."
    }

    LaunchedEffect(Unit) {
        if (!hasPermission) permissionLauncher.launch(Manifest.permission.CAMERA)
    }

    androidx.compose.runtime.DisposableEffect(lifecycleOwner, hasPermission, executor) {
        if (hasPermission) {
            val providerFuture = ProcessCameraProvider.getInstance(context)
            providerFuture.addListener({
                runCatching {
                    val provider = providerFuture.get()
                    val preview = androidx.camera.core.Preview.Builder().build().also { it.surfaceProvider = previewView.surfaceProvider }
                    provider.unbindAll()
                    val camera = provider.bindToLifecycle(
                        lifecycleOwner, CameraSelector.DEFAULT_BACK_CAMERA, preview, imageCapture
                    )
                    camera.cameraControl.enableTorch(flashEnabled)
                }.onFailure {
                    cameraError = "Kamera tidak dapat dibuka: ${it.localizedMessage ?: "error"}"
                }
            }, ContextCompat.getMainExecutor(context))
        }
        onDispose {
            runCatching { ProcessCameraProvider.getInstance(context).get().unbindAll() }
            executor.shutdown()
        }
    }

    Dialog(
        onDismissRequest = onClose,
        properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)
    ) {
        Box(Modifier.fillMaxSize().background(Color.Black)) {
            if (hasPermission) {
                AndroidView(factory = { previewView }, modifier = Modifier.fillMaxSize())
            } else {
                Column(
                    Modifier.align(Alignment.Center).padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(Icons.Default.CameraAlt, null, tint = Color.White, modifier = Modifier.size(42.dp))
                    Text("Izinkan akses kamera untuk scan meter.", color = Color.White)
                    Button(onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) }) { Text("Izinkan kamera") }
                }
            }

            Row(
                Modifier.fillMaxWidth().align(Alignment.TopCenter).background(Color(0xCC07182D))
                    .systemBarsPadding().padding(horizontal = 14.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onClose) { Icon(Icons.Default.Close, "Tutup", tint = Color.White) }
                Column(Modifier.weight(1f)) {
                    Text("Scan Meter", color = Color.White, style = MaterialTheme.typography.titleLarge)
                    Text("Posisikan angka kWh di dalam kotak", color = Color(0xFFD6E5F5), style = MaterialTheme.typography.bodySmall)
                }
                Icon(Icons.Default.Bolt, null, tint = Color(0xFFFFD166), modifier = Modifier.size(24.dp))
            }

            Box(
                Modifier.fillMaxWidth(0.84f).aspectRatio(2.7f).align(Alignment.Center)
                    .border(3.dp, Color(0xFFFFD400), RoundedCornerShape(8.dp))
            ) {
                Text(
                    "Arahkan angka meter ke area ini",
                    color = Color.White,
                    style = MaterialTheme.typography.labelSmall,
                    modifier = Modifier.align(Alignment.BottomCenter)
                        .background(Color(0x99000000), RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp))
                        .padding(horizontal = 9.dp, vertical = 5.dp)
                )
            }

            cameraError?.let {
                Text(it, color = Color.White, modifier = Modifier.align(Alignment.Center)
                    .background(Color(0xAA9B1C1C), RoundedCornerShape(8.dp)).padding(12.dp))
            }

            Row(
                Modifier.fillMaxWidth().align(Alignment.BottomCenter).background(Color(0xDD07111F))
                    .systemBarsPadding().padding(horizontal = 22.dp, vertical = 18.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onClose) {
                    Icon(Icons.Default.Close, null, tint = Color.White)
                    Text(" Tutup", color = Color.White)
                }
                FilledIconButton(
                    onClick = {
                        if (!isCapturing && hasPermission) {
                            isCapturing = true
                            imageCapture.flashMode = if (flashEnabled) ImageCapture.FLASH_MODE_ON else ImageCapture.FLASH_MODE_OFF
                            imageCapture.takePicture(executor, object : ImageCapture.OnImageCapturedCallback() {
                                @ExperimentalGetImage
                                @androidx.annotation.OptIn(ExperimentalGetImage::class)
                                override fun onCaptureSuccess(image: ImageProxy) {
                                    val croppedBitmap = try {
                                        cropToMeterGuide(image)
                                    } catch (exception: Exception) {
                                        null
                                    } finally {
                                        image.close()
                                    }

                                    if (croppedBitmap == null) {
                                        isCapturing = false
                                        cameraError = "Gagal memotong area meter. Coba ambil foto lagi."
                                        return
                                    }

                                    val input = InputImage.fromBitmap(croppedBitmap, 0)
                                    TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS).process(input)
                                        .addOnSuccessListener { result ->
                                            // Only consider a meter-style six-digit reading from an OCR line.
                                            // This prevents nearby printed values such as "4.3" from winning.
                                            val candidate = extractMeterReadingCandidate(result)
                                            onResult(candidate, result.text,
                                                if (candidate != null) "Hasil OCR ditemukan. Ketuk hasilnya untuk mengisi saldo meter."
                                                else "Angka kWh belum terdeteksi di area kotak. Atur posisi meter dan coba lagi.")
                                        }
                                        .addOnFailureListener { onResult(null, "", "OCR gagal membaca area meter. Silakan coba lagi atau isi manual.") }
                                        .addOnCompleteListener {
                                            croppedBitmap.recycle()
                                            isCapturing = false
                                        }
                                }
                                override fun onError(exception: ImageCaptureException) {
                                    isCapturing = false
                                    cameraError = "Gagal mengambil foto: ${exception.message}"
                                }
                            })
                        }
                    },
                    enabled = !isCapturing && hasPermission,
                    modifier = Modifier.size(74.dp),
                    colors = IconButtonDefaults.filledIconButtonColors(containerColor = PrimaryBlue, contentColor = Color.White)
                ) {
                    if (isCapturing) CircularProgressIndicator(color = Color.White, modifier = Modifier.size(28.dp))
                    else Icon(Icons.Default.CameraAlt, "Ambil foto meter", modifier = Modifier.size(32.dp))
                }
                TextButton(onClick = { flashEnabled = !flashEnabled }) {
                    Icon(if (flashEnabled) Icons.Default.FlashOn else Icons.Default.FlashOff, "Flash", tint = Color.White)
                    Text(" Flash", color = Color.White)
                }
            }
        }
    }
}

@Composable
private fun ReadingDialog(
    initialCandidate: String?,
    recognizedText: String?,
    initialMessage: String?,
    onDismiss: () -> Unit,
    onSave: (String, Long) -> Unit
) {
    // Field remains editable; the user chooses when to apply the OCR suggestion.
    var balance by rememberSaveable(initialCandidate) { mutableStateOf("") }
    // Candidate is selected by the LCD-priority OCR extractor before this dialog opens.
    // Do not re-parse the full OCR text here.
    val ocrSuggestedValue = initialCandidate?.takeIf { it.isNotBlank() }
    val todayUtc = java.time.LocalDate.now().atStartOfDay(java.time.ZoneOffset.UTC).toInstant().toEpochMilli()
    var recordedDate by rememberSaveable { mutableStateOf(todayUtc) }
    var showDatePicker by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Catat pembacaan meter") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Masukkan sisa kWh yang tampil di meter saat pembacaan dilakukan.")
                OutlinedTextField(
                    value = balance,
                    onValueChange = { balance = it },
                    label = { Text("Saldo meter (kWh)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )
                if (ocrSuggestedValue == null) {
                    initialMessage?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
                } else {
                    Button(
                        onClick = { balance = ocrSuggestedValue },
                        modifier = Modifier.fillMaxWidth(),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Gunakan hasil OCR: $ocrSuggestedValue kWh")
                            Text(
                                "Ketuk untuk mengisi saldo (tetap bisa diedit)",
                                style = MaterialTheme.typography.labelSmall
                            )
                        }
                    }
                }
                recognizedText?.takeIf { it.isNotBlank() }?.let {
                    Text("Teks terbaca: ${it.take(160)}", style = MaterialTheme.typography.labelSmall)
                }
                DatePickerField("Tanggal pencatatan", recordedDate) { showDatePicker = true }
                Text("Hasil OCR hanya kandidat. Periksa dan koreksi angka sebelum menyimpan.", style = MaterialTheme.typography.bodySmall)
            }
        },
        confirmButton = {
            Button(onClick = { onSave(balance, recordedDate) }, enabled = balance.isNotBlank()) { Text("Simpan") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Batal") } }
    )
    if (showDatePicker) {
        TokenTrackDatePickerDialog(
            initialDateMillis = recordedDate,
            onDismiss = { showDatePicker = false },
            onDateSelected = { recordedDate = it; showDatePicker = false }
        )
    }
}

@Composable
private fun TokenTrackBrandedSplash() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Navy)
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(190.dp)
                .align(Alignment.BottomCenter)
        ) {
            val w = size.width
            val h = size.height

            val backWave = Path().apply {
                moveTo(0f, h * 0.42f)
                cubicTo(w * 0.22f, h * 0.18f, w * 0.34f, h * 0.82f, w * 0.58f, h * 0.62f)
                cubicTo(w * 0.76f, h * 0.48f, w * 0.86f, h * 0.16f, w, h * 0.08f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(
                backWave,
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF07599B), Color(0xFF086DB5)),
                    startY = 0f,
                    endY = h
                )
            )

            val frontWave = Path().apply {
                moveTo(0f, h * 0.68f)
                cubicTo(w * 0.20f, h * 0.48f, w * 0.34f, h * 0.78f, w * 0.54f, h * 0.82f)
                cubicTo(w * 0.75f, h * 0.88f, w * 0.84f, h * 0.56f, w, h * 0.43f)
                lineTo(w, h)
                lineTo(0f, h)
                close()
            }
            drawPath(
                frontWave,
                Brush.verticalGradient(
                    colors = listOf(Color(0xFF0878C9), Color(0xFF00549A)),
                    startY = h * 0.35f,
                    endY = h
                )
            )
        }

        Column(
            modifier = Modifier
                .align(Alignment.Center)
                .offset(y = (-12).dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_splash_logo),
                contentDescription = "TokenTrack",
                modifier = Modifier.size(120.dp)
            )
            Text(
                text = "TokenTrack",
                color = Color.White,
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = "Pantau energi,\nkendalikan penggunaan.",
                color = Color.White,
                style = MaterialTheme.typography.titleMedium,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                lineHeight = 25.sp
            )
        }
    }
}

@Preview(showBackground = true, widthDp = 360, heightDp = 780)
@Composable
private fun TokenTrackBrandedSplashPreview() {
    TokenTrackTheme {
        TokenTrackBrandedSplash()
    }
}

@Preview(showBackground = true)
@Composable
private fun DashboardContentPreview() {
    TokenTrackTheme {
        DashboardContent(
            state = TokenTrackUiState(
                isLoading = false,
                meterName = "Rumah",
                actualBalance = "142,8 kWh",
                projectedBalance = "136,4 kWh",
                averageDaily = "2,36 kWh/hari",
                remainingDays = "57,8 hari",
                monthlyUsage = "70,68 kWh",
                estimatedValue = "—",
                transactions = listOf(TransactionRowUi("Pembelian token", "Dibeli: 27 Nov 2026 • Rp100.000", "+68,5 kWh", true, 1L, "preview-purchase"))
            ),
            googleAccountName = "Abdul Salim",
            onAddPurchase = {},
            onAddReading = {},
            onScanMeter = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun SetupDialogPreview() {
    TokenTrackTheme { SetupDialog { _, _, _ -> } }
}

@Preview(showBackground = true)
@Composable
private fun FabActionPreview() {
    TokenTrackTheme { FabAction("Beli token", Icons.Default.Bolt) {} }
}

@Preview(showBackground = true)
@Composable
private fun PurchaseDialogPreview() {
    TokenTrackTheme { PurchaseDialog({}, { _, _, _, _ -> }) }
}

@Preview(showBackground = true)
@Composable
private fun ReadingDialogPreview() {
    TokenTrackTheme { ReadingDialog(null, null, null, {}, { _, _ -> }) }
}


/**
 * Finds the first numeric value immediately following a kWh label in OCR text.
 * Many prepaid meter displays omit the decimal separator in OCR output; for
 * a six-digit reading such as 162201, interpret the last two digits as decimals
 * and return 1622.01. The suggestion is only applied when the user taps it.
 */
/**
 * Selects only a six-digit meter reading from ML Kit's individual OCR lines.
 * The image passed to ML Kit is already cropped to the yellow scanner guide.
 * Candidate lines are ranked by their bounding-box area, favoring the large
 * LCD digits and ignoring small printed specifications such as "4.3".
 *
 * Six digits are formatted with two decimals: 162179 -> 1621.79.
 * If no six-digit candidate exists, return null rather than guessing.
 */
private fun extractMeterReadingCandidate(result: MlKitText): String? {
    data class Candidate(val value: String, val area: Long)

    val candidates = result.textBlocks
        .flatMap { it.lines }
        .mapNotNull { line ->
            val match = Regex("""(?<!\d)(\d{4}[.,]\d{2}|\d{6})(?!\d)""")
                .find(line.text) ?: return@mapNotNull null

            val digits = match.groupValues[1].filter(Char::isDigit)
            if (digits.length != 6) return@mapNotNull null

            val box = line.boundingBox
            val area = if (box == null) 0L else
                box.width().toLong().coerceAtLeast(0) *
                    box.height().toLong().coerceAtLeast(0)

            Candidate(normalizeMeterOcrCandidate(digits), area)
        }

    return candidates.maxByOrNull { it.area }?.value
}

private fun normalizeMeterOcrCandidate(candidate: String): String {
    val value = candidate.trim().replace(',', '.')
    return if (value.matches(Regex("""\\d{6}"""))) {
        "${value.dropLast(2)}.${value.takeLast(2)}"
    } else value
}

/**
 * Formats the raw digit-only amount using Indonesian thousands separators.
 * The ViewModel still receives only digits, so persistence remains a Long Rupiah value.
 */
private fun formatRupiahInput(rawDigits: String): String {
    if (rawDigits.isBlank()) return ""
    val amount = rawDigits.trimStart('0').ifEmpty { "0" }
    return amount.reversed()
        .chunked(3)
        .joinToString(".")
        .reversed()
}


@Preview(showBackground = true)
@Composable
private fun ReportsContentPreview() {
    TokenTrackTheme {
        ReportsContent(
            TokenTrackUiState(
                isLoading = false,
                monthlyUsage = "70,68 kWh",
                averageDaily = "2,36 kWh/hari",
                monthlyEstimatedCost = "Rp102.137",
                monthlyReports = listOf(
                    MonthlyReportRowUi("November 2026", "19 Okt – 17 Nov 2026", "70,68 kWh", "Rp102.137", true),
                    MonthlyReportRowUi("Oktober 2026", "19 Sep – 18 Okt 2026", "65,20 kWh", "Rp94.211", true)
                ),
                reportBars = listOf(
                    "Jun" to 62.4f,
                    "Jul" to 58.2f,
                    "Agu" to 73.1f,
                    "Sep" to 68.7f,
                    "Okt" to 81.2f,
                    "Nov" to 70.68f
                )
            )
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun TariffDialogPreview() {
    TokenTrackTheme {
        TariffDialog(onDismiss = {}, onSave = { _, _ -> })
    }
}


@Preview(showBackground = true)
@Composable
private fun TransactionCardCollapsedPreview() {
    TokenTrackTheme {
        TransactionCard(
            row = TransactionRowUi(
                title = "Pembelian token",
                subtitle = "Dibeli: 29 Nov 2026 • Dicatat: 29 Nov 2026 • Rp20.000",
                amount = "+26,7 kWh",
                isPurchase = true,
                sortTimestamp = 1L,
                recordId = "preview-purchase"
            ),
            isExpanded = false,
            onCardClick = {},
            onEdit = {},
            onDelete = {}
        )
    }
}

@Preview(showBackground = true)
@Composable
private fun TransactionCardExpandedPreview() {
    TokenTrackTheme {
        TransactionCard(
            row = TransactionRowUi(
                title = "Pembelian token",
                subtitle = "Dibeli: 29 Nov 2026 • Dicatat: 29 Nov 2026 • Rp20.000",
                amount = "+26,7 kWh",
                isPurchase = true,
                sortTimestamp = 1L,
                recordId = "preview-purchase"
            ),
            isExpanded = true,
            onCardClick = {},
            onEdit = {},
            onDelete = {}
        )
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
private fun ReportsSummaryGridPreview() {
    val zone = java.time.ZoneId.systemDefault()
    val now = java.time.LocalDate.now().withDayOfMonth(1)
    val reports = (0..5).map { offset ->
        val month = now.minusMonths(offset.toLong())
        MonthlyReportRowUi(
            monthLabel = month.month.name,
            periodLabel = "1 – 27 ${month.month.name}",
            usageKwh = "68.4 kWh",
            estimatedCost = "Rp98.800",
            hasTariff = true,
            monthStartEpochMillis = month.atStartOfDay(zone).toInstant().toEpochMilli(),
            usageMilliKwh = 68_400L,
            estimatedCostRupiah = 98_800L,
            hasUsageData = true,
            elapsedMillis = 27L * 86_400_000L
        )
    }
    TokenTrackTheme {
        ReportsContent(
            TokenTrackUiState(
                monthlyReports = reports
            )
        )
    }
}

private fun parseKwhValue(value: String): Double? =
    Regex("[0-9]+(?:[.,][0-9]+)?").find(value)?.value?.replace(",", ".")?.toDoubleOrNull()

private fun parseDaysValue(value: String): Double? =
    Regex("[0-9]+(?:[.,][0-9]+)?").find(value)?.value?.replace(",", ".")?.toDoubleOrNull()

private fun shouldShowLowBalanceAlert(
    state: TokenTrackUiState,
    balanceThreshold: Int,
    daysThreshold: Int
): Boolean {
    val balance = parseKwhValue(state.projectedBalance) ?: return false
    val days = parseDaysValue(state.remainingDays)
    return balance <= balanceThreshold || (days != null && days <= daysThreshold)
}

@Composable
private fun LowBalanceAlertCard(state: TokenTrackUiState) {
    val balance = parseKwhValue(state.projectedBalance)
    val days = parseDaysValue(state.remainingDays)
    Card(
        Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF3E0))
    ) {
        Row(
            Modifier.fillMaxWidth().padding(16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = Color(0xFFB86A00))
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text("Token listrik hampir habis", fontWeight = FontWeight.SemiBold, color = Color(0xFF8A4B00))
                Text(
                    buildString {
                        append(balance?.let { String.format(java.util.Locale.forLanguageTag("id-ID"), "%.1f kWh tersisa", it) } ?: state.projectedBalance)
                        if (days != null) append(" • ± ${days.toInt()} hari lagi")
                    },
                    style = MaterialTheme.typography.bodyMedium
                )
                Text("Silakan isi ulang token listrik Anda.", style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

@Composable
private fun LowBalanceAlertSettingsCard(
    enabled: Boolean,
    balanceThreshold: Int,
    daysThreshold: Int,
    onChanged: (Boolean, Int, Int) -> Unit
) {
    Card(
        Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = SoftBlue)
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.NotificationsActive, contentDescription = null, tint = PrimaryBlue)
                Spacer(Modifier.size(10.dp))
                Column(Modifier.weight(1f)) {
                    Text("Peringatan token hampir habis", fontWeight = FontWeight.SemiBold)
                    Text("Ingatkan sebelum listrik padam", style = MaterialTheme.typography.bodySmall)
                }
                Switch(checked = enabled, onCheckedChange = { onChanged(it, balanceThreshold, daysThreshold) })
            }
            if (enabled) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Batas sisa listrik", style = MaterialTheme.typography.bodyMedium)
                        Text("$balanceThreshold kWh", fontWeight = FontWeight.SemiBold)
                    }
                    androidx.compose.material3.Slider(
                        value = balanceThreshold.toFloat(),
                        onValueChange = { onChanged(true, it.toInt().coerceIn(5, 100), daysThreshold) },
                        valueRange = 5f..100f,
                        steps = 18
                    )
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Batas estimasi sisa hari", style = MaterialTheme.typography.bodyMedium)
                        Text("$daysThreshold hari", fontWeight = FontWeight.SemiBold)
                    }
                    androidx.compose.material3.Slider(
                        value = daysThreshold.toFloat(),
                        onValueChange = { onChanged(true, balanceThreshold, it.toInt().coerceIn(1, 30)) },
                        valueRange = 1f..30f,
                        steps = 28
                    )
                    Text(
                        "Peringatan muncul jika sisa kWh ATAU estimasi sisa hari mencapai batas.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
