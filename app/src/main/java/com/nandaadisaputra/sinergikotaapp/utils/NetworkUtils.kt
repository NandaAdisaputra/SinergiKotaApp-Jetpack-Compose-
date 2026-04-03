package com.nandaadisaputra.sinergikotaapp.utils

import java.io.*
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

object NetworkUtils {

    // =========================
    // BASIC CONNECTION
    // =========================
    fun getConnection(urlTarget: String, method: String): HttpURLConnection {
        val url = URL(urlTarget)
        val conn = url.openConnection() as HttpURLConnection

        conn.requestMethod = method
        conn.setRequestProperty("Accept", "application/json")
        conn.connectTimeout = 15000
        conn.readTimeout = 15000

        if (method == "POST" || method == "PUT") {
            conn.doOutput = true
        }

        return conn
    }

    // =========================
    //  READ RESPONSE
    // =========================
    fun readStream(stream: InputStream): String {
        return BufferedReader(InputStreamReader(stream)).use { it.readText() }
    }

    // =========================
    // POST FORM (x-www-form-urlencoded)
    // =========================
    fun writePostData(conn: HttpURLConnection, params: Map<String, String>) {

        conn.setRequestProperty("Content-Type", "application/x-www-form-urlencoded")

        val result = params.map {
            "${URLEncoder.encode(it.key, "UTF-8")}=${URLEncoder.encode(it.value, "UTF-8")}"
        }.joinToString("&")

        BufferedWriter(OutputStreamWriter(conn.outputStream)).use {
            it.write(result)
            it.flush()
        }
    }

    // =========================
    // HANDLE ERROR STREAM (PENTING!)
    // =========================
    fun getResponse(conn: HttpURLConnection): String {
        return try {
            if (conn.responseCode in 200..299) {
                readStream(conn.inputStream)
            } else {
                readStream(conn.errorStream)
            }
        } catch (e: Exception) {
            "Error membaca response"
        }
    }
}