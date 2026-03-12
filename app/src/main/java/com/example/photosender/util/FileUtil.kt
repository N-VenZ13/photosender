package com.example.photosender.util

import android.content.Context
import android.net.Uri
import androidx.core.content.FileProvider
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

fun Context.createImageFileUri(): Uri {
    // Membuat nama file yang unik berdasarkan waktu
    val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
    val imageFileName = "JPEG_" + timeStamp + "_"

    // Simpan di folder cache aplikasi agar tidak mengotori gallery utama
    val storageDir = File(cacheDir, "images")
    if (!storageDir.exists()) {
        storageDir.mkdirs()
    }

    val imageFile = File.createTempFile(
        imageFileName, /* prefix */
        ".jpg", /* suffix */
        storageDir /* directory */
    )

    // Mengembalikan URI menggunakan FileProvider yang kita buat di Manifest tadi
    return FileProvider.getUriForFile(
        this,
        "${packageName}.provider",
        imageFile
    )
}