package com.example.photosender.viewmodel

import android.net.Uri
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.photosender.firebase.FirebaseRepository

class MainViewModel : ViewModel() {

    // Inisialisasi Firebase Repository
    private val repository = FirebaseRepository()

    // State untuk Form Input
    var name by mutableStateOf("")
    var email by mutableStateOf("")
    var phone by mutableStateOf("")

    // State untuk menyimpan URI Gambar yang dipilih/difoto
    var imageUri by mutableStateOf<Uri?>(null)

    // State untuk menampilkan indikator loading
    var isLoading by mutableStateOf(false)

    /**
     * Fungsi untuk memproses data.
     * Akan dipanggil saat tombol "Kirim Email" diklik.
     */
    fun processAndUploadData(
        onSuccess: () -> Unit,
        onError: (String) -> Unit
    ) {
        // Validasi Sederhana
        if (name.isBlank() || email.isBlank()) {
            onError("Nama dan Email harus diisi!")
            return
        }
        if (imageUri == null) {
            onError("Silakan ambil foto atau pilih dari gallery terlebih dahulu!")
            return
        }

        // Mulai Loading
        isLoading = true

        // Panggil fungsi dari FirebaseRepository
        repository.uploadData(
            name = name,
            email = email,
            phone = phone,
            imageUri = imageUri!!,
            onSuccess = {
                isLoading = false
                onSuccess() // Beritahu UI bahwa upload sukses
            },
            onError = { exception ->
                isLoading = false
                onError(exception.message ?: "Terjadi kesalahan yang tidak diketahui")
            }
        )
    }

}