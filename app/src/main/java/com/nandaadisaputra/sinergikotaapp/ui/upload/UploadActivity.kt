package com.nandaadisaputra.sinergikotaapp.ui.upload

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModelProvider
import com.nandaadisaputra.sinergikotaapp.ui.theme.SinergiKotaAppTheme
import com.nandaadisaputra.sinergikotaapp.viewmodel.UploadViewModel

class UploadActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val viewModel = ViewModelProvider(this)[UploadViewModel::class.java]

        setContent {
            SinergiKotaAppTheme {
                UploadScreen(
                    viewModel = viewModel,
                    onSuccess = { finish() }
                )
            }
        }
    }
}