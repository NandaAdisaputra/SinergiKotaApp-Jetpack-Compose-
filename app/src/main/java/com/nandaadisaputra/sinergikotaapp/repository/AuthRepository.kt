package com.nandaadisaputra.sinergikotaapp.repository

import com.nandaadisaputra.sinergikotaapp.model.User
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

class AuthRepository {
    interface LoginCallback {
        fun onSuccess(user: User)
        fun onError(message: String)
    }

    fun login(username: String, pass: String, callback: LoginCallback) {
        Thread {
            try {
                // Ganti URL dengan endpoint API Anda
                val url = URL("http://10.0.2.2/api/login")
                val conn = url.openConnection() as HttpURLConnection
                conn.requestMethod = "POST"
                conn.doOutput = true

                val postData = "username=" + URLEncoder.encode(username, "UTF-8") +
                        "&password=" + URLEncoder.encode(pass, "UTF-8")

                conn.outputStream.use { it.write(postData.toByteArray()) }

                if (conn.responseCode == HttpURLConnection.HTTP_OK) {
                    val res = conn.inputStream.bufferedReader().use { it.readText() }
                    val json = JSONObject(res)
                    val user = User(
                        id = json.getInt("id"),
                        username = json.getString("username"),
                        fullName = json.getString("fullName")
                    )
                    callback.onSuccess(user)
                } else {
                    callback.onError("Login Gagal: Akun tidak ditemukan")
                }
                conn.disconnect()
            } catch (e: Exception) {
                callback.onError("Koneksi Error: ${e.message}")
            }
        }.start()
    }
}