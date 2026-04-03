package com.nandaadisaputra.sinergikotaapp.ui.login

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.lifecycle.ViewModelProvider
import com.nandaadisaputra.sinergikotaapp.ui.home.HomeActivity
import com.nandaadisaputra.sinergikotaapp.ui.theme.SinergiKotaAppTheme
import com.nandaadisaputra.sinergikotaapp.viewmodel.LoginViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // 1. Inisialisasi ViewModel
        val loginViewModel = ViewModelProvider(this)[LoginViewModel::class.java]

        setContent {
            SinergiKotaAppTheme {
                // 2. Observasi State User dari ViewModel
                val user = loginViewModel.userData.value

                // 3. Logika Navigasi: Jika data user terisi, pindah ke HomeActivity
                LaunchedEffect(user) {
                    if (user != null) {
                        val intent = Intent(this@MainActivity, HomeActivity::class.java)
                        startActivity(intent)
                        finish() // Menutup MainActivity agar user tidak bisa kembali ke Login via tombol back
                    }
                }

                Scaffold(modifier = Modifier.Companion.fillMaxSize()) { innerPadding ->
                    Surface(
                        modifier = Modifier.Companion
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        // 4. Tampilkan LoginScreen selama proses login belum sukses
                        LoginScreen(viewModel = loginViewModel)
                    }
                }
            }
        }
    }
}