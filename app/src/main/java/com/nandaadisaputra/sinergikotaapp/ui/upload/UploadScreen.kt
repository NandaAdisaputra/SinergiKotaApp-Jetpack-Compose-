package com.nandaadisaputra.sinergikotaapp.ui.upload

// ========================
// IMPORT
// ========================

// Untuk decode gambar ke Bitmap

// Untuk menangani URI dari galeri

// Launcher ambil file dari galeri

// Komponen UI gambar

// Background dan layout

// Scroll

// Shape

// Material 3

// State Compose

// Alignment

// Modifier

// Clip (rounded corner)

// Warna
// Bitmap ke Compose Image
// Scaling gambar
// Context Android
// Font
// Ukuran
// Preview
// ViewModel
// File handling
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.nandaadisaputra.sinergikotaapp.viewmodel.UploadViewModel
import java.io.File
import java.io.FileOutputStream


// ========================
// UI UPLOAD SCREEN
// ========================
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun UploadScreen(
    viewModel: UploadViewModel,
    onSuccess: () -> Unit
) {

    // Ambil context
    val context = LocalContext.current

    // ========================
    // STATE FORM
    // ========================
    var title by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var lat by remember { mutableStateOf("") }
    var lon by remember { mutableStateOf("") }
    var selectedFile by remember { mutableStateOf<File?>(null) }

    // State untuk preview gambar
    var bitmap by remember { mutableStateOf<android.graphics.Bitmap?>(null) }

    // State dari ViewModel
    val isLoading = viewModel.isLoading.value
    val statusMessage = viewModel.statusMessage.value
    val isSuccess = viewModel.uploadSuccess.value

    // ========================
    // LAUNCHER GALERI
    // ========================
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->

        uri?.let {

            // 1. Konversi URI → File (untuk upload API)
            val tempFile = File(
                context.cacheDir,
                "temp_upload_${System.currentTimeMillis()}.jpg"
            )

            context.contentResolver.openInputStream(it)?.use { input ->
                FileOutputStream(tempFile).use { output ->
                    input.copyTo(output)
                }
            }

            selectedFile = tempFile

            // 2. Konversi URI → Bitmap (untuk preview)
            context.contentResolver.openInputStream(it)?.use { input ->
                bitmap = BitmapFactory.decodeStream(input)
            }
        }
    }

    // ========================
    // EFFECT JIKA BERHASIL
    // ========================
    LaunchedEffect(isSuccess) {
        if (isSuccess) onSuccess()
    }

    // ========================
    // SCAFFOLD (LAYOUT UTAMA)
    // ========================
    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text("Unggah Laporan", fontWeight = FontWeight.Bold)
                }
            )
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Spacer(modifier = Modifier.height(10.dp))

            // ========================
            // PREVIEW GAMBAR
            // ========================
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .clip(RoundedCornerShape(16.dp)),
                elevation = CardDefaults.cardElevation(4.dp)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xFFE0E0E0)),
                    contentAlignment = Alignment.Center
                ) {

                    // Jika ada gambar
                    bitmap?.let {
                        Image(
                            bitmap = it.asImageBitmap(),
                            contentDescription = null,
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Crop
                        )
                    }
                    // Jika belum ada
                        ?: Text("Belum ada foto", color = Color.Gray)
                }
            }

            // ========================
            // BUTTON PILIH GAMBAR
            // ========================
            OutlinedButton(
                onClick = { launcher.launch("image/*") },
                modifier = Modifier
                    .align(Alignment.End)
                    .padding(top = 12.dp),
                shape = RoundedCornerShape(20.dp)
            ) {
                Text("GANTI GAMBAR")
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ========================
            // INPUT JUDUL
            // ========================
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Judul Laporan") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            Spacer(modifier = Modifier.height(12.dp))

            // ========================
            // INPUT DESKRIPSI
            // ========================
            OutlinedTextField(
                value = desc,
                onValueChange = { desc = it },
                label = { Text("Deskripsi Lengkap") },
                modifier = Modifier.fillMaxWidth(),
                minLines = 4
            )

            Spacer(modifier = Modifier.height(12.dp))

            // ========================
            // INPUT LAT & LON
            // ========================
            Row(modifier = Modifier.fillMaxWidth()) {

                OutlinedTextField(
                    value = lat,
                    onValueChange = { lat = it },
                    label = { Text("Latitude") },
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 4.dp)
                )

                OutlinedTextField(
                    value = lon,
                    onValueChange = { lon = it },
                    label = { Text("Longitude") },
                    modifier = Modifier
                        .weight(1f)
                        .padding(start = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(32.dp))

            // ========================
            // BUTTON KIRIM
            // ========================
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp),
                contentAlignment = Alignment.Center
            ) {

                if (isLoading) {
                    // Loading
                    CircularProgressIndicator()
                } else {
                    // Tombol kirim
                    Button(
                        onClick = {
                            viewModel.submit_report(
                                title, desc, lat, lon, selectedFile
                            )
                        },
                        modifier = Modifier.fillMaxSize(),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF2196F3)
                        )
                    ) {
                        Text("KIRIM LAPORAN", fontSize = 16.sp, color = Color.White)
                    }
                }
            }

            // ========================
            // PESAN STATUS
            // ========================
            statusMessage?.let {
                Text(
                    text = it,
                    color = Color.Red,
                    modifier = Modifier.padding(vertical = 16.dp)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}


// ========================
// PREVIEW
// ========================
@Preview(showBackground = true)
@Composable
fun UploadScreenPreview() {

    val fakeViewModel = object : UploadViewModel() {

        // State khusus preview
        private val fakeLoading = mutableStateOf(false)
        private val fakeMessage = mutableStateOf("Contoh error upload")
        private val fakeSuccess = mutableStateOf(false)

        override val isLoading: State<Boolean> = fakeLoading
        override val statusMessage: State<String?> = fakeMessage
        override val uploadSuccess: State<Boolean> = fakeSuccess

        override fun submit_report(
            title: String,
            desc: String,
            lat: String,
            lon: String,
            file: File?
        ) {
            // TANPA Handler → aman untuk preview
            fakeLoading.value = false
            fakeMessage.value = "Preview: upload gagal"
            fakeSuccess.value = false
        }
    }

    UploadScreen(
        viewModel = fakeViewModel,
        onSuccess = {}
    )
}