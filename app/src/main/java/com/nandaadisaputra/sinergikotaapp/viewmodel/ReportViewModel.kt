package com.nandaadisaputra.sinergikotaapp.viewmodel

import android.os.Handler
import android.os.Looper
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.nandaadisaputra.sinergikotaapp.model.Report
import com.nandaadisaputra.sinergikotaapp.repository.ReportRepository
import java.io.File

// =========================
// 🔥 HARUS OPEN (BIAR BISA DIPAKAI DI PREVIEW)
// =========================
open class ReportViewModel : ViewModel() {

    private val repo = ReportRepository()
    private val mainHandler = Handler(Looper.getMainLooper())

    // =========================
    // STATE INTERNAL (PRIVATE)
    // =========================
    private val _reports = mutableStateOf<List<Report>>(emptyList())
    private val _isLoading = mutableStateOf(false)
    private val _errorMessage = mutableStateOf<String?>(null)

    // =========================
    // STATE PUBLIC (HARUS OPEN)
    // =========================
    open val reports: State<List<Report>> = _reports
    open val isLoading: State<Boolean> = _isLoading
    open val errorMessage: State<String?> = _errorMessage

    // =========================
    // GET DATA
    // =========================
    open fun fetch_reports() {

        _isLoading.value = true
        _errorMessage.value = null

        repo.getAllReports(object : ReportRepository.ReportCallback {

            override fun onSuccess(reportsData: List<Report>) {
                mainHandler.post {
                    _isLoading.value = false
                    _reports.value = reportsData
                }
            }

            override fun onError(message: String) {
                mainHandler.post {
                    _isLoading.value = false
                    _errorMessage.value = message
                }
            }
        })
    }

    // =========================
    // UPLOAD DATA
    // =========================
    open fun upload_report(
        title: String,
        description: String,
        latitude: String,
        longitude: String,
        imageFile: File?
    ) {

        // VALIDASI INPUT
        if (title.isEmpty() || description.isEmpty() ||
            latitude.isEmpty() || longitude.isEmpty() || imageFile == null
        ) {
            _errorMessage.value = "Semua field dan gambar wajib diisi!"
            return
        }

        _isLoading.value = true
        _errorMessage.value = null

        repo.uploadReport(
            title,
            description,
            latitude,
            longitude,
            imageFile,
            object : ReportRepository.UploadCallback {

                override fun onSuccess(msg: String) {
                    mainHandler.post {
                        _isLoading.value = false
                        _errorMessage.value = msg

                        // Refresh otomatis
                        fetch_reports()
                    }
                }

                override fun onError(msg: String) {
                    mainHandler.post {
                        _isLoading.value = false
                        _errorMessage.value = msg
                    }
                }
            }
        )
    }

    // =========================
    // CLEAR MESSAGE
    // =========================
    open fun clear_message() {
        _errorMessage.value = null
    }
}