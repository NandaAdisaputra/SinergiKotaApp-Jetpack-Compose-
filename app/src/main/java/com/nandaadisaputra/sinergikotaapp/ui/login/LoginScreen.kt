package com.nandaadisaputra.sinergikotaapp.ui.login

// Import layout dasar Compose (Column, Row, Spacer, dll)
import androidx.compose.foundation.layout.*
// Import komponen Material 3 (TextField, Button, dll)
import androidx.compose.material3.*
// State di Compose (remember, mutableStateOf)
import androidx.compose.runtime.*
// Untuk mengatur alignment (tengah, kanan, dll)
import androidx.compose.ui.Alignment
// Modifier untuk styling (padding, size, dll)
import androidx.compose.ui.Modifier
// Untuk warna (misalnya warna merah error)
import androidx.compose.ui.graphics.Color
// Untuk menyembunyikan password (••••)
import androidx.compose.ui.text.input.PasswordVisualTransformation
// Untuk preview tampilan di Android Studio
import androidx.compose.ui.tooling.preview.Preview
// Untuk ukuran (dp)
import androidx.compose.ui.unit.dp
// Import ViewModel yang digunakan
import com.nandaadisaputra.sinergikotaapp.viewmodel.LoginViewModel



// Fungsi Composable utama untuk tampilan Login
@Composable
fun LoginScreen(viewModel: LoginViewModel) {

    // State untuk menyimpan input username
    var username by remember { mutableStateOf("") }

    // State untuk menyimpan input password
    var password by remember { mutableStateOf("") }

    // Mengambil status loading dari ViewModel
    val loading = viewModel.isLoading.value

    // Mengambil pesan status (error/sukses)
    val message = viewModel.statusMessage.value

    // Layout utama menggunakan Column (vertikal)
    Column(
        modifier = Modifier
            .fillMaxSize() // memenuhi layar
            .padding(24.dp), // jarak dalam
        horizontalAlignment = Alignment.CenterHorizontally, // rata tengah horizontal
        verticalArrangement = Arrangement.Center // rata tengah vertikal
    ) {

        // Judul halaman
        Text(
            text = "Login Sinergi Kota",
            style = MaterialTheme.typography.headlineMedium
        )

        // Jarak
        Spacer(modifier = Modifier.height(32.dp))

        // ========================
        // INPUT USERNAME
        // ========================
        OutlinedTextField(
            value = username, // nilai input
            onValueChange = { username = it }, // ketika diketik
            label = { Text("Username") }, // label
            modifier = Modifier.fillMaxWidth(), // full lebar
            enabled = !loading, // disable saat loading
            singleLine = true // satu baris
        )

        Spacer(modifier = Modifier.height(16.dp))

        // ========================
        // INPUT PASSWORD
        // ========================
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            visualTransformation = PasswordVisualTransformation(), // sembunyikan teks
            modifier = Modifier.fillMaxWidth(),
            enabled = !loading,
            singleLine = true
        )

        Spacer(modifier = Modifier.height(24.dp))

        // ========================
        // BUTTON ATAU LOADING
        // ========================
        if (loading) {
            // Jika sedang loading → tampilkan loading
            CircularProgressIndicator()
        } else {
            // Jika tidak loading → tampilkan tombol
            Button(
                onClick = {
                    // Validasi jika kosong
                    if (username.isEmpty() || password.isEmpty()) {
                        viewModel.setMessage("Username dan Password wajib diisi")
                    } else {
                        // Panggil fungsi login di ViewModel
                        viewModel.login_user(username, password)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                enabled = username.isNotEmpty() && password.isNotEmpty() // aktif jika tidak kosong
            ) {
                Text("MASUK")
            }
        }

        // ========================
        // PESAN ERROR / STATUS
        // ========================
        if (message.isNotEmpty()) {
            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = message, // tampilkan pesan
                color = Color.Red // warna merah (error)
            )
        }
    }
}


// ========================
// PREVIEW (UNTUK DESIGN)
// ========================
@Preview(showBackground = true)
@Composable
fun LoginScreenPreview() {

    // Dummy ViewModel (agar preview tidak error)
    val dummyViewModel = object : LoginViewModel() {}

    // Tampilkan LoginScreen dengan dummy data
    LoginScreen(viewModel = dummyViewModel)
}