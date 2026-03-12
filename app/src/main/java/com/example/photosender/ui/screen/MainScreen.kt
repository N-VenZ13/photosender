package com.example.photosender.ui.screen

import android.Manifest
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.photosender.util.createImageFileUri
import com.example.photosender.util.sendEmailWithAttachment
import com.example.photosender.viewmodel.MainViewModel

@Composable
fun MainScreen(viewModel: MainViewModel = viewModel()) {
    val context = LocalContext.current

    // State sementara untuk menyimpan URI sebelum kamera mengembalikan hasil
    var tempImageUri by remember { mutableStateOf<Uri?>(null) }

    // Launcher untuk Hasil Gallery
    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.imageUri = uri
        }
    }

    // Launcher untuk Hasil Kamera
    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && tempImageUri != null) {
            viewModel.imageUri = tempImageUri
        }
    }

    // Launcher untuk Meminta Izin Kamera
    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            // Jika izin diberikan, buat URI kosong lalu buka kamera
            val uri = context.createImageFileUri()
            tempImageUri = uri
            cameraLauncher.launch(uri)
        } else {
            Toast.makeText(context, "Izin Kamera ditolak!", Toast.LENGTH_SHORT).show()
        }
    }

    // UI Layout Utama
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = "Photo Sender Prototype",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(bottom = 24.dp, top = 32.dp)
        )

        // Form Input
        OutlinedTextField(
            value = viewModel.name,
            onValueChange = { viewModel.name = it },
            label = { Text("Nama") },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = viewModel.email,
            onValueChange = { viewModel.email = it },
            label = { Text("Email Tujuan") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(8.dp))

        OutlinedTextField(
            value = viewModel.phone,
            onValueChange = { viewModel.phone = it },
            label = { Text("Nomor HP (Opsional)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(24.dp))

        // Tombol Kamera & Gallery
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly
        ) {
            Button(onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) }) {
                Text("Ambil Foto")
            }
            Button(onClick = { galleryLauncher.launch("image/*") }) {
                Text("Pilih Gallery")
            }
        }
        Spacer(modifier = Modifier.height(24.dp))

        // Preview Foto
        if (viewModel.imageUri != null) {
            Text("Preview Foto:", fontWeight = FontWeight.SemiBold)
            Spacer(modifier = Modifier.height(8.dp))
            AsyncImage(
                model = viewModel.imageUri,
                contentDescription = "Preview Image",
                modifier = Modifier
                    .size(200.dp)
                    .padding(8.dp),
                contentScale = ContentScale.Crop
            )
        } else {
            Box(
                modifier = Modifier
                    .size(200.dp)
                    .padding(8.dp),
                contentAlignment = Alignment.Center
            ) {
                Text("Belum ada foto")
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Tombol Kirim Email & Loading Indicator
        if (viewModel.isLoading) {
            CircularProgressIndicator()
            Text("Mengupload data ke Firebase...")
        } else {
            Button(
                onClick = {
                    viewModel.processAndUploadData(
                        onSuccess = {
                            Toast.makeText(context, "Upload Firebase Sukses!", Toast.LENGTH_SHORT).show()
                            // Buka Email Intent
                            sendEmailWithAttachment(
                                context = context,
                                emailTo = viewModel.email,
                                imageUri = viewModel.imageUri!!
                            )
                        },
                        onError = { errorMsg ->
                            Toast.makeText(context, errorMsg, Toast.LENGTH_LONG).show()
                        }
                    )
                },
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Text("Kirim Email")
            }
        }
    }
}