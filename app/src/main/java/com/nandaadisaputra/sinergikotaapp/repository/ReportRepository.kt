package com.nandaadisaputra.sinergikotaapp.repository

import android.os.Handler
import android.os.Looper
import com.nandaadisaputra.sinergikotaapp.model.Report
import com.nandaadisaputra.sinergikotaapp.network.ApiService
import com.nandaadisaputra.sinergikotaapp.utils.NetworkUtils
import org.json.JSONArray
import org.json.JSONObject
import java.io.DataOutputStream
import java.io.File
import java.io.FileInputStream
import java.net.HttpURLConnection
import java.net.URL

class ReportRepository {

    private val mainHandler = Handler(Looper.getMainLooper())

    // =========================
    // CALLBACK
    // =========================
    interface ReportCallback {
        fun onSuccess(reports: List<Report>)
        fun onError(message: String)
    }

    interface UploadCallback {
        fun onSuccess(message: String)
        fun onError(message: String)
    }

    // =========================
    // GET ALL REPORT
    // =========================
    fun getAllReports(callback: ReportCallback) {

        Thread {
            try {
                val conn = NetworkUtils.getConnection(
                    ApiService.ENDPOINT_REPORTS,
                    "GET"
                )

                if (conn.responseCode == HttpURLConnection.HTTP_OK) {

                    val res = NetworkUtils.readStream(conn.inputStream)
                    val jsonArray = JSONArray(res)
                    val list = mutableListOf<Report>()

                    for (i in 0 until jsonArray.length()) {
                        val item = jsonArray.getJSONObject(i)

                        list.add(
                            Report(
                                id = item.getInt("id"),
                                title = item.getString("title"),
                                description = item.getString("description"),
                                latitude = item.getDouble("latitude"),
                                longitude = item.getDouble("longitude"),
                                imagePath = item.getString("imagePath"),
                                createdDate = item.getString("createdDate")
                            )
                        )
                    }

                    mainHandler.post {
                        callback.onSuccess(list)
                    }

                } else {
                    mainHandler.post {
                        callback.onError("Gagal memuat data (${conn.responseCode})")
                    }
                }

                conn.disconnect()

            } catch (e: Exception) {
                mainHandler.post {
                    callback.onError("Error: ${e.message}")
                }
            }
        }.start()
    }

    // =========================
    // UPLOAD REPORT (MULTIPART)
    // =========================
    fun uploadReport(
        title: String,
        description: String,
        latitude: String,
        longitude: String,
        imageFile: File,
        callback: UploadCallback
    ) {

        Thread {
            try {
                val boundary = "----WebKitFormBoundary${System.currentTimeMillis()}"
                val lineEnd = "\r\n"
                val twoHyphens = "--"

                val url = URL(ApiService.ENDPOINT_REPORTS)
                val conn = url.openConnection() as HttpURLConnection

                conn.requestMethod = "POST"
                conn.doInput = true
                conn.doOutput = true
                conn.useCaches = false

                conn.setRequestProperty("Connection", "Keep-Alive")
                conn.setRequestProperty("Content-Type", "multipart/form-data; boundary=$boundary")

                val outputStream = DataOutputStream(conn.outputStream)

                // fungsi kirim text
                fun addText(name: String, value: String) {
                    outputStream.writeBytes(twoHyphens + boundary + lineEnd)
                    outputStream.writeBytes("Content-Disposition: form-data; name=\"$name\"$lineEnd$lineEnd")
                    outputStream.writeBytes(value + lineEnd)
                }

                // kirim field text
                addText("title", title)
                addText("description", description)
                addText("latitude", latitude)
                addText("longitude", longitude)

                // kirim file
                outputStream.writeBytes(twoHyphens + boundary + lineEnd)
                outputStream.writeBytes(
                    "Content-Disposition: form-data; name=\"image\"; filename=\"${imageFile.name}\"$lineEnd"
                )
                outputStream.writeBytes("Content-Type: image/jpeg$lineEnd$lineEnd")

                val fileInputStream = FileInputStream(imageFile)
                val buffer = ByteArray(1024)
                var bytesRead: Int

                while (fileInputStream.read(buffer).also { bytesRead = it } != -1) {
                    outputStream.write(buffer, 0, bytesRead)
                }

                outputStream.writeBytes(lineEnd)
                fileInputStream.close()

                // end boundary
                outputStream.writeBytes(twoHyphens + boundary + twoHyphens + lineEnd)

                outputStream.flush()
                outputStream.close()

                // RESPONSE
                val responseCode = conn.responseCode

                if (responseCode == HttpURLConnection.HTTP_OK) {

                    val res = NetworkUtils.readStream(conn.inputStream)
                    val json = JSONObject(res)

                    mainHandler.post {
                        callback.onSuccess(json.getString("message"))
                    }

                } else {
                    mainHandler.post {
                        callback.onError("Upload gagal ($responseCode)")
                    }
                }

                conn.disconnect()

            } catch (e: Exception) {
                mainHandler.post {
                    callback.onError("Error: ${e.message}")
                }
            }
        }.start()
    }
}