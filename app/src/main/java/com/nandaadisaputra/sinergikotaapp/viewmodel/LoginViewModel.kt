package com.nandaadisaputra.sinergikotaapp.viewmodel

import android.os.Handler
import android.os.Looper
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.lifecycle.ViewModel
import com.nandaadisaputra.sinergikotaapp.model.User
import com.nandaadisaputra.sinergikotaapp.repository.AuthRepository

open class LoginViewModel : ViewModel() {

    private val repo = AuthRepository()
    private val mainHandler = Handler(Looper.getMainLooper())

    private val _isLoading = mutableStateOf(false)
    val isLoading: State<Boolean> = _isLoading

    private val _statusMessage = mutableStateOf("")
    val statusMessage: State<String> = _statusMessage

    private val _userData = mutableStateOf<User?>(null)
    val userData: State<User?> = _userData

    // Setter untuk message (WAJIB)
    fun setMessage(msg: String) {
        _statusMessage.value = msg
    }

    fun login_user(u: String, p: String) {

        if (u.isEmpty() || p.isEmpty()) {
            _statusMessage.value = "Input tidak boleh kosong"
            return
        }

        _isLoading.value = true
        _statusMessage.value = ""

        repo.login(u, p, object : AuthRepository.LoginCallback {

            override fun onSuccess(user: User) {
                mainHandler.post {
                    _isLoading.value = false
                    _userData.value = user
                    _statusMessage.value = "Selamat datang, ${user.fullName}"
                }
            }

            override fun onError(message: String) {
                mainHandler.post {
                    _isLoading.value = false
                    _statusMessage.value = message
                }
            }
        })
    }
}