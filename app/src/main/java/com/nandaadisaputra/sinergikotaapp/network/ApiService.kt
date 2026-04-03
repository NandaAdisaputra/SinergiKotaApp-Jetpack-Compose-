package com.nandaadisaputra.sinergikotaapp.network

/**
 * Menggunakan 'object' agar ApiService bersifat Singleton.
 * Singleton memastikan hanya ada satu instansi yang dikelola memori,
 * mirip dengan penggunaan 'static' pada Java.
 */
object ApiService {

    /**
     * BASE_URL: Alamat utama server.
     * IP "10.0.2.2" adalah gerbang khusus bagi Emulator Android
     * untuk memanggil 'localhost' di komputer pengembang.
     * Port 5000 disesuaikan dengan port server backend (misal: Flask/ASP.NET).
     */
    private const val BASE_URL = "http://10.0.2.2:5000/api"

    /**
     * END_POINT_LOGIN: Alamat lengkap untuk fungsi masuk.
     * Konstruksi: http://10.0.2.2:5000/api/auth/login
     */
    const val END_POINT_LOGIN = "$BASE_URL/auth/login"


    /**
     * Endpoint laporan (Reports).
     * Digunakan untuk dua fungsi:
     * 1. GET: Mengambil daftar laporan (List)
     * 2. POST: Mengunggah laporan baru (Multipart Form Data)
     */
    const val ENDPOINT_REPORTS = "$BASE_URL/reports"
}