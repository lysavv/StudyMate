package com.example.studymate

import android.content.ContentValues
import android.content.Context
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper

class DatabaseHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "studymate.db"
        private const val DATABASE_VERSION = 1

        // Nama Tabel dan Kolom
        const val TABLE_JADWAL = "table_jadwal"
        const val KEY_ID = "id"
        const val KEY_HARI = "hari"
        const val KEY_WAKTU = "waktu"
        const val KEY_MAPEL = "mapel"
        const val KEY_RUANG = "ruang"
        const val KEY_IKON = "ikon"
        const val KEY_BG_RES = "bg_res"
        const val KEY_STATUS = "status" // 0 untuk belum selesai, 1 untuk selesai
    }

    override fun onCreate(db: SQLiteDatabase?) {
        val createTable = ("CREATE TABLE " + TABLE_JADWAL + "("
                + KEY_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + KEY_HARI + " TEXT,"
                + KEY_WAKTU + " TEXT,"
                + KEY_MAPEL + " TEXT,"
                + KEY_RUANG + " TEXT,"
                + KEY_IKON + " TEXT,"
                + KEY_BG_RES + " INTEGER,"
                + KEY_STATUS + " INTEGER" + ")")
        db?.execSQL(createTable)
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        db?.execSQL("DROP TABLE IF EXISTS $TABLE_JADWAL")
        onCreate(db)
    }

    // 1. Fungsi Tambah Data (Insert)
    fun insertJadwal(jadwal: JadwalData, hari: String): Long {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(KEY_HARI, hari)
            put(KEY_WAKTU, jadwal.waktu)
            put(KEY_MAPEL, jadwal.mapel)
            put(KEY_RUANG, jadwal.ruang)
            put(KEY_IKON, jadwal.ikon)
            put(KEY_BG_RES, jadwal.bgTimeRes)
            put(KEY_STATUS, if (jadwal.isCompleted) 1 else 0)
        }
        val id = db.insert(TABLE_JADWAL, null, values)
        db.close()
        return id
    }

    // 2. Fungsi Ambil Data Berdasarkan Hari (Read)
    fun getJadwalByHari(hari: String): ArrayList<JadwalData> {
        val listJadwal = ArrayList<JadwalData>()
        val selectQuery = "SELECT * FROM $TABLE_JADWAL WHERE $KEY_HARI = ?"
        val db = this.readableDatabase
        val cursor = db.rawQuery(selectQuery, arrayOf(hari))

        if (cursor.moveToFirst()) {
            do {
                val id = cursor.getInt(cursor.getColumnIndexOrThrow(KEY_ID))
                val waktu = cursor.getString(cursor.getColumnIndexOrThrow(KEY_WAKTU))
                val mapel = cursor.getString(cursor.getColumnIndexOrThrow(KEY_MAPEL))
                val ruang = cursor.getString(cursor.getColumnIndexOrThrow(KEY_RUANG))
                val ikon = cursor.getString(cursor.getColumnIndexOrThrow(KEY_IKON))
                val bgRes = cursor.getInt(cursor.getColumnIndexOrThrow(KEY_BG_RES))
                val status = cursor.getInt(cursor.getColumnIndexOrThrow(KEY_STATUS))

                val jadwal = JadwalData(
                    id = id,
                    waktu = waktu,
                    mapel = mapel,
                    ruang = ruang,
                    ikon = ikon,
                    bgTimeRes = bgRes,
                    isCompleted = status == 1
                )
                listJadwal.add(jadwal)
            } while (cursor.moveToNext())
        }
        cursor.close()
        db.close()
        return listJadwal
    }

    // 3. Fungsi Update Data (Update)
    fun updateJadwal(jadwal: JadwalData, hari: String): Int {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(KEY_HARI, hari)
            put(KEY_WAKTU, jadwal.waktu)
            put(KEY_MAPEL, jadwal.mapel)
            put(KEY_RUANG, jadwal.ruang)
            put(KEY_IKON, jadwal.ikon)
            put(KEY_BG_RES, jadwal.bgTimeRes)
            put(KEY_STATUS, if (jadwal.isCompleted) 1 else 0)
        }
        val result = db.update(TABLE_JADWAL, values, "$KEY_ID = ?", arrayOf(jadwal.id.toString()))
        db.close()
        return result
    }

    // 4. Fungsi Hapus Data (Delete)
    fun deleteJadwal(id: Int) {
        val db = this.writableDatabase
        db.delete(TABLE_JADWAL, "$KEY_ID = ?", arrayOf(id.toString()))
        db.close()
    }

    // 5. Fungsi Update Status Ceklis Saja
    fun updateStatusCeklis(id: Int, isChecked: Boolean) {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(KEY_STATUS, if (isChecked) 1 else 0)
        }
        db.update(TABLE_JADWAL, values, "$KEY_ID = ?", arrayOf(id.toString()))
        db.close()
    }
}