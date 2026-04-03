package com.nandaadisaputra.sinergikotaapp.ui.home

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelProvider
import com.nandaadisaputra.sinergikotaapp.ui.login.MainActivity
import com.nandaadisaputra.sinergikotaapp.ui.upload.UploadActivity
import com.nandaadisaputra.sinergikotaapp.ui.theme.SinergiKotaAppTheme
import com.nandaadisaputra.sinergikotaapp.viewmodel.ReportViewModel

class HomeActivity : ComponentActivity() {

    private lateinit var reportViewModel: ReportViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Memungkinkan tampilan memenuhi layar hingga ke bawah status bar
        enableEdgeToEdge()

        // Inisialisasi ViewModel untuk data Laporan
        reportViewModel = ViewModelProvider(this)[ReportViewModel::class.java]

        setContent {
            SinergiKotaAppTheme {
                Scaffold(modifier = Modifier.Companion.fillMaxSize()) { innerPadding ->
                    Surface(
                        modifier = Modifier.Companion
                            .fillMaxSize()
                            .padding(innerPadding),
                        color = MaterialTheme.colorScheme.background
                    ) {
                        // Memanggil Screen Home yang berisi LazyColumn (pengganti RecyclerView)
                        HomeScreen(
                            viewModel = reportViewModel,
                            onAddClick = {
                                // Navigasi ke halaman Tambah Laporan
                                val intent = Intent(this@HomeActivity, UploadActivity::class.java)
                                startActivity(intent)
                            },
                            onLogoutClick = {
                                // Fungsi Logout: Kembali ke MainActivity dan hapus history activity
                                val intent = Intent(this@HomeActivity, MainActivity::class.java)
                                intent.flags =
                                    Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                                startActivity(intent)
                                finish()
                            }
                        )
                    }
                }
            }
        }
    }

    /**
     * Penting untuk LKS: onResume memastikan data selalu segar (refresh)
     * setiap kali user kembali dari halaman Upload.
     */
    override fun onResume() {
        super.onResume()
        reportViewModel.fetch_reports()
    }
}