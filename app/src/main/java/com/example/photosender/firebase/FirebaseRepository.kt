package com.example.photosender.firebase

import android.net.Uri
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.storage.FirebaseStorage
import java.util.UUID


class FirebaseRepository {

    // Hanya inisialisasi Firestore (Storage kita hapus)
    private val firestoreDb = FirebaseFirestore.getInstance()

    fun uploadData(
        name: String,
        email: String,
        phone: String,
        imageUri: Uri, // Tetap menerima imageUri tapi tidak diupload ke Firebase
        onSuccess: () -> Unit,
        onError: (Exception) -> Unit
    ) {
        // Langsung siapkan data untuk disimpan ke Firestore
        val userData = hashMapOf(
            "name" to name,
            "email" to email,
            "phone" to phone,
            "photo_status" to "Attached in Email (Not uploaded to cloud)",
            "timestamp" to System.currentTimeMillis()
        )

        // Simpan data ke collection "users" di Firestore
        firestoreDb.collection("users")
            .add(userData)
            .addOnSuccessListener {
                // SUKSES SIMPAN DATA
                onSuccess()
            }
            .addOnFailureListener { e ->
                onError(e) // Gagal simpan ke Firestore
            }
    }

//    in buht premiuym
//    // Inisialisasi Firebase
//    private val storageRef = FirebaseStorage.getInstance().reference
//    private val firestoreDb = FirebaseFirestore.getInstance()
//
//    /**
//     * Fungsi untuk upload gambar dan simpan data user.
//     * Menggunakan callback (onSuccess, onError) agar mudah digunakan di ViewModel.
//     */
//    fun uploadData(
//        name: String,
//        email: String,
//        phone: String,
//        imageUri: Uri,
//        onSuccess: () -> Unit,
//        onError: (Exception) -> Unit
//    ) {
//        // 1. Buat nama file unik untuk foto di Storage
//        val fileName = UUID.randomUUID().toString() + ".jpg"
//        val imageRef = storageRef.child("images/$fileName")
//
//        // 2. Mulai proses upload foto
//        imageRef.putFile(imageUri)
//            .addOnSuccessListener {
//                // Jika foto berhasil diupload, kita ambil URL download-nya
//                imageRef.downloadUrl.addOnSuccessListener { downloadUrl ->
//
//                    // 3. Siapkan data yang akan disimpan ke Firestore
//                    val userData = hashMapOf(
//                        "name" to name,
//                        "email" to email,
//                        "phone" to phone,
//                        "imageUrl" to downloadUrl.toString(),
//                        "timestamp" to System.currentTimeMillis()
//                    )
//
//                    // 4. Simpan data ke collection "users" di Firestore
//                    firestoreDb.collection("users")
//                        .add(userData)
//                        .addOnSuccessListener {
//                            // SEMUA SUKSES (Upload Foto & Simpan Data)
//                            onSuccess()
//                        }
//                        .addOnFailureListener { e ->
//                            onError(e) // Gagal simpan ke Firestore
//                        }
//
//                }.addOnFailureListener { e ->
//                    onError(e) // Gagal mendapatkan URL
//                }
//            }
//            .addOnFailureListener { e ->
//                onError(e) // Gagal upload foto
//            }
//    }
}