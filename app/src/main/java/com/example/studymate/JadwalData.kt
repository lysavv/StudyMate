package com.example.studymate

data class JadwalData(
    val id: Int = 0,               // Tambahan untuk SQLite & ID Reminder
    val waktu: String,
    val mapel: String,
    val ruang: String,
    val ikon: String,
    val bgTimeRes: Int,            // ID Drawable warna jam asli dari UI
    var isCompleted: Boolean = false // Tambahan untuk fitur ceklis/selesai
)