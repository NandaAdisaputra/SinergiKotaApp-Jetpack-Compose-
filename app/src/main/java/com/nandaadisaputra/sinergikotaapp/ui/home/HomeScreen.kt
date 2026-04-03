package com.nandaadisaputra.sinergikotaapp.ui.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ExitToApp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nandaadisaputra.sinergikotaapp.model.Report
import com.nandaadisaputra.sinergikotaapp.viewmodel.ReportViewModel

// ========================
// HOME SCREEN
// ========================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    viewModel: ReportViewModel,
    onAddClick: () -> Unit,
    onLogoutClick: () -> Unit
) {

    // Dipanggil saat pertama kali composable dijalankan
    LaunchedEffect(Unit) {
        viewModel.fetch_reports()
    }

    // ========================
    // AMBIL STATE DARI VIEWMODEL
    // ========================
    val reports = viewModel.reports.value
    val isLoading = viewModel.isLoading.value
    val errorMessage = viewModel.errorMessage.value

    Scaffold(
        topBar = {
            // ========================
            // APP BAR
            // ========================
            TopAppBar(
                title = { Text("Sinergi Kota", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = onLogoutClick) {
                        Icon(
                            imageVector = Icons.Default.ExitToApp,
                            contentDescription = "Logout",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            )
        },

        // ========================
        // FLOATING BUTTON (TAMBAH)
        // ========================
        floatingActionButton = {
            FloatingActionButton(
                onClick = onAddClick,
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White
            ) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Laporan")
            }
        }

    ) { padding ->

        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {

            // ========================
            // KONDISI LOADING
            // ========================
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            // ========================
            // KONDISI ERROR
            // ========================
            else if (errorMessage != null) {
                Text(
                    text = errorMessage,
                    color = Color.Red,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .padding(16.dp)
                )
            }

            // ========================
            // DATA KOSONG
            // ========================
            else if (reports.isEmpty()) {
                Text(
                    text = "Belum ada laporan masuk.",
                    modifier = Modifier.align(Alignment.Center)
                )
            }

            // ========================
            // DATA ADA
            // ========================
            else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    item {
                        Text(
                            text = "Daftar Laporan Masyarakat",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(bottom = 8.dp)
                        )
                    }

                    // Loop data laporan
                    items(reports) { report ->
                        ReportItem(report)
                    }
                }
            }
        }
    }
}

// ========================
// ITEM CARD LAPORAN
// ========================
@Composable
fun ReportItem(report: Report) {

    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(2.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {

        Column(modifier = Modifier.padding(16.dp)) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {

                // Judul laporan
                Text(
                    text = report.title,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )

                // Tanggal
                Text(
                    text = report.createdDate,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.Gray
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Deskripsi
            Text(
                text = report.description,
                style = MaterialTheme.typography.bodyMedium,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
                lineHeight = 20.sp
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Lokasi
            Text(
                text = "Lokasi: ${report.latitude}, ${report.longitude}",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.secondary
            )
        }
    }
}
// ========================
// FAKE VIEWMODEL UNTUK PREVIEW
// ========================
class FakeReportViewModel : ReportViewModel() {

    private val fakeReports = mutableStateOf(
        listOf(
            Report(
                id = 1,
                title = "Jalan Rusak",
                description = "Jalan berlubang besar dan membahayakan pengguna.",
                latitude = -6.9,
                longitude = 110.4,
                imagePath = "",
                createdDate = "01 Apr 2026"
            ),
            Report(
                id = 2,
                title = "Lampu Mati",
                description = "Lampu jalan mati sudah 3 hari.",
                latitude = -6.8,
                longitude = 110.3,
                imagePath = "",
                createdDate = "30 Mar 2026"
            )
        )
    )

    private val fakeLoading = mutableStateOf(false)
    private val fakeError = mutableStateOf<String?>(null)

    override val reports: State<List<Report>> = fakeReports
    override val isLoading: State<Boolean> = fakeLoading
    override val errorMessage: State<String?> = fakeError

    // JANGAN ADA NETWORK / HANDLER DI PREVIEW
    override fun fetch_reports() {
        // kosongkan saja
    }
}

// ========================
// PREVIEW NORMAL
// ========================
@Preview(showBackground = true)
@Composable
fun HomeScreenPreview() {

    val fakeVM = FakeReportViewModel()

    HomeScreen(
        viewModel = fakeVM,
        onAddClick = {},
        onLogoutClick = {}
    )
}

// ========================
// PREVIEW LOADING
// ========================
@Preview(showBackground = true)
@Composable
fun HomeScreenLoadingPreview() {

    val fakeVM = FakeReportViewModel().apply {
        (isLoading as MutableState<Boolean>).value = true
    }

    HomeScreen(
        viewModel = fakeVM,
        onAddClick = {},
        onLogoutClick = {}
    )
}

// ========================
// PREVIEW ERROR
// ========================
@Preview(showBackground = true)
@Composable
fun HomeScreenErrorPreview() {

    val fakeVM = FakeReportViewModel().apply {
        (errorMessage as MutableState<String?>).value = "Gagal mengambil data"
    }

    HomeScreen(
        viewModel = fakeVM,
        onAddClick = {},
        onLogoutClick = {}
    )
}