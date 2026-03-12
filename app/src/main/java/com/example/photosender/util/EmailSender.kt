package com.example.photosender.util

import android.content.Context
import android.content.Intent
import android.net.Uri

fun sendEmailWithAttachment(context: Context, emailTo: String, imageUri: Uri) {
    val intent = Intent(Intent.ACTION_SEND).apply {
        // Tipe data email dan attachment
        type = "message/rfc822"

        // Memasukkan alamat email tujuan
        putExtra(Intent.EXTRA_EMAIL, arrayOf(emailTo))

        // Memasukkan Subjek email
        putExtra(Intent.EXTRA_SUBJECT, "Data Prototype: Foto Baru")

        // Memasukkan isi pesan email
        putExtra(Intent.EXTRA_TEXT, "Halo,\n\nBerikut adalah foto yang dikirim dari aplikasi Prototype Anda.")

        // MELAMPIRKAN FOTO
        putExtra(Intent.EXTRA_STREAM, imageUri)

        // Memberikan izin kepada aplikasi email untuk membaca foto kita
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }

    // Membuka chooser aplikasi email (Gmail, Outlook, dll)
    context.startActivity(Intent.createChooser(intent, "Kirim Email menggunakan..."))
}