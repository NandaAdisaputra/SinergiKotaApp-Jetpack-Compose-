package com.nandaadisaputra.sinergikotaapp.viewmodel

import android.os.Handler
import android.os.Looper
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.nandaadisaputra.sinergikotaapp.repository.ReportRepository
import java.io.File

// ========================
// VIEWMODEL (HARUS OPEN)
// ========================
open class UploadViewModel : ViewModel() {

    private val repository = ReportRepository()
    private val mainHandler = Handler(Looper.getMainLooper())

    // ========================
    // STATE INTERNAL (PRIVATE)
    // ========================
    private val _isLoading = mutableStateOf(false)
    private val _statusMessage = mutableStateOf<String?>(null)
    private val _uploadSuccess = mutableStateOf(false)

    // ========================
    // STATE PUBLIC (HARUS OPEN)
    // ========================
    open val isLoading: State<Boolean> = _isLoading
    open val statusMessage: State<String?> = _statusMessage
    open val uploadSuccess: State<Boolean> = _uploadSuccess

    // ========================
    // FUNCTION UPLOAD (HARUS OPEN)
    // ========================
    open fun submit_report(
        title: String,
        desc: String,
        lat: String,
        lon: String,
        file: File?
    ) {

        // Validasi input
        if (title.isEmpty() || desc.isEmpty() || lat.isEmpty() || lon.isEmpty() || file == null) {
            _statusMessage.value = "Semua kolom dan gambar wajib diisi"
            return
        }

        _isLoading.value = true
        _statusMessage.value = null

        // Panggil repository
        repository.uploadReport(title, desc, lat, lon, file,
            object : ReportRepository.UploadCallback {

                override fun onSuccess(message: String) {
                    mainHandler.post {
                        _isLoading.value = false
                        _statusMessage.value = message
                        _uploadSuccess.value = true
                    }
                }

                override fun onError(message: String) {
                    mainHandler.post {
                        _isLoading.value = false
                        _statusMessage.value = message
                        _uploadSuccess.value = false
                    }
                }
            })
    }

    // Reset pesan
    fun resetStatus() {
        _statusMessage.value = null
    }
}