package com.example.studymate

import android.graphics.Color
import android.os.Bundle
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.PopupMenu
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import java.util.Calendar
import java.util.Locale

class JadwalActivity : AppCompatActivity(), JadwalAdapter.OnJadwalClickListener {

    private var hariAktif = "Senin"
    private var warnaDipilih = R.drawable.bg_time_blue
    private lateinit var adapter: JadwalAdapter
    private val listJadwalHariIni = ArrayList<JadwalData>()
    private lateinit var rvJadwal: RecyclerView
    private lateinit var dbHelper: DatabaseHelper

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_jadwal)

        dbHelper = DatabaseHelper(this)

        val btnBack = findViewById<ImageView>(R.id.btnBack)
        val btnAdd = findViewById<ImageView>(R.id.btnAdd)
        rvJadwal = findViewById(R.id.rvJadwal)

        btnBack.setOnClickListener { finish() }
        btnAdd.setOnClickListener { showJadwalDialog(null) }

        adapter = JadwalAdapter(listJadwalHariIni, this)
        rvJadwal.layoutManager = LinearLayoutManager(this)
        rvJadwal.adapter = adapter

        setupTabClicks()
        setHariOtomatis()
    }

    private fun setHariOtomatis() {
        val calendar = Calendar.getInstance()
        val namaHariIni = calendar.getDisplayName(Calendar.DAY_OF_WEEK, Calendar.LONG, Locale("id", "ID"))

        val idTabTarget = when (namaHariIni) {
            "Senin" -> R.id.tabSenin
            "Selasa" -> R.id.tabSelasa
            "Rabu" -> R.id.tabRabu
            "Kamis" -> R.id.tabKamis
            "Jumat" -> R.id.tabJumat
            "Sabtu" -> R.id.tabSabtu
            "Minggu" -> R.id.tabMinggu
            else -> R.id.tabSenin
        }

        val tabView = findViewById<TextView>(idTabTarget)
        if (tabView != null) {
            updateTabSelection(tabView, namaHariIni ?: "Senin")
        } else {
            muatDataDariDatabase()
        }
    }

    private fun muatDataDariDatabase() {
        listJadwalHariIni.clear()
        val dataReal = dbHelper.getJadwalByHari(hariAktif)
        listJadwalHariIni.addAll(dataReal)
        adapter.updateData(listJadwalHariIni)
    }

    private fun setupTabClicks() {
        val tabs = mapOf(
            findViewById<TextView>(R.id.tabSenin) to "Senin",
            findViewById<TextView>(R.id.tabSelasa) to "Selasa",
            findViewById<TextView>(R.id.tabRabu) to "Rabu",
            findViewById<TextView>(R.id.tabKamis) to "Kamis",
            findViewById<TextView>(R.id.tabJumat) to "Jumat",
            findViewById<TextView>(R.id.tabSabtu) to "Sabtu",
            findViewById<TextView>(R.id.tabMinggu) to "Minggu"
        )

        tabs.forEach { (tabView, hari) ->
            tabView?.setOnClickListener {
                updateTabSelection(tabView, hari)
            }
        }
    }

    private fun updateTabSelection(selectedTab: TextView, hari: String) {
        hariAktif = hari

        val allTabs = listOf(
            findViewById<TextView>(R.id.tabSenin),
            findViewById<TextView>(R.id.tabSelasa),
            findViewById<TextView>(R.id.tabRabu),
            findViewById<TextView>(R.id.tabKamis),
            findViewById<TextView>(R.id.tabJumat),
            findViewById<TextView>(R.id.tabSabtu),
            findViewById<TextView>(R.id.tabMinggu)
        )

        allTabs.forEach { tab ->
            tab?.setBackgroundResource(R.drawable.bg_tab_inactive)
            tab?.setTextColor(Color.parseColor("#64748B"))
            tab?.typeface = null
        }

        selectedTab.setBackgroundResource(R.drawable.bg_tab_active)
        selectedTab.setTextColor(Color.parseColor("#FFFFFF"))
        selectedTab.setTypeface(null, android.graphics.Typeface.BOLD)

        muatDataDariDatabase()
    }

    // --- POPUP MENU SAAT TOMBOL LIHAT JADWAL/DROPDOWN DIKLIK ---
    override fun onEditClick(data: JadwalData) {
        val posisi = listJadwalHariIni.indexOf(data)
        val viewHolder = rvJadwal.findViewHolderForAdapterPosition(posisi)
        val viewTombol = viewHolder?.itemView?.findViewById<ImageView>(R.id.btnEditJadwal)

        if (viewTombol != null) {
            val popup = PopupMenu(this, viewTombol)
            popup.menu.add("Edit Jadwal")
            popup.menu.add("Hapus Jadwal")

            popup.setOnMenuItemClickListener { item ->
                when (item.title) {
                    "Edit Jadwal" -> {
                        showJadwalDialog(data)
                        true
                    }
                    "Hapus Jadwal" -> {
                        tampilkanDialogHapus(data)
                        true
                    }
                    else -> false
                }
            }
            popup.show()
        } else {
            showJadwalDialog(data)
        }
    }

    override fun onDeleteClick(data: JadwalData) {
        onEditClick(data)
    }

    override fun onStatusChange(data: JadwalData, isChecked: Boolean) {
        data.isCompleted = isChecked
        dbHelper.updateStatusCeklis(data.id, isChecked)
        if (isChecked) {
            Toast.makeText(this, "'${data.mapel}' selesai!", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showJadwalDialog(jadwalLama: JadwalData?) {
        val dialog = android.app.Dialog(this)
        dialog.setContentView(R.layout.dialog_add_jadwal)
        dialog.window?.setBackgroundDrawableResource(android.R.color.transparent)
        dialog.window?.setLayout(
            ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT
        )

        val tvTitle = dialog.findViewById<TextView>(R.id.tvTitle)
        val etMapel = dialog.findViewById<EditText>(R.id.etMapel)
        val etWaktu = dialog.findViewById<EditText>(R.id.etWaktu)
        val etRuang = dialog.findViewById<EditText>(R.id.etRuang)
        val btnBatal = dialog.findViewById<Button>(R.id.btnBatal)
        val btnSimpan = dialog.findViewById<Button>(R.id.btnSimpan)
        val spinnerHari = dialog.findViewById<Spinner>(R.id.spinnerHari)

        val daftarHari = listOf("Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu", "Minggu")
        val adapterSpinner = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, daftarHari)
        spinnerHari.adapter = adapterSpinner

        val colorBlue = dialog.findViewById<ImageView>(R.id.colorBlue)
        val colorPurple = dialog.findViewById<ImageView>(R.id.colorPurple)
        val colorGreen = dialog.findViewById<ImageView>(R.id.colorGreen)
        val colorOrange = dialog.findViewById<ImageView>(R.id.colorOrange)
        val colorPink = dialog.findViewById<ImageView>(R.id.colorPink)

        if (jadwalLama != null) {
            tvTitle?.text = "Edit Jadwal"
            etMapel.setText(jadwalLama.mapel)
            etWaktu.setText(jadwalLama.waktu)
            etRuang.setText(jadwalLama.ruang)
            spinnerHari.setSelection(daftarHari.indexOf(hariAktif))
            warnaDipilih = jadwalLama.bgTimeRes
        } else {
            tvTitle?.text = "Tambah Jadwal"
            spinnerHari.setSelection(daftarHari.indexOf(hariAktif))
            warnaDipilih = R.drawable.bg_time_blue
        }

        setInitialColorHighlight(colorBlue, colorPurple, colorGreen, colorOrange, colorPink)

        colorBlue?.setOnClickListener { warnaDipilih = R.drawable.bg_time_blue; highlightSelectedColor(colorBlue, colorPurple, colorGreen, colorOrange, colorPink, colorBlue) }
        colorPurple?.setOnClickListener { warnaDipilih = R.drawable.bg_time_purple; highlightSelectedColor(colorBlue, colorPurple, colorGreen, colorOrange, colorPink, colorPurple) }
        colorGreen?.setOnClickListener { warnaDipilih = R.drawable.bg_time_green; highlightSelectedColor(colorBlue, colorPurple, colorGreen, colorOrange, colorPink, colorGreen) }
        colorOrange?.setOnClickListener { warnaDipilih = R.drawable.bg_time_orange; highlightSelectedColor(colorBlue, colorPurple, colorGreen, colorOrange, colorPink, colorOrange) }
        colorPink?.setOnClickListener { warnaDipilih = R.drawable.bg_time_pink; highlightSelectedColor(colorBlue, colorPurple, colorGreen, colorOrange, colorPink, colorPink) }

        btnBatal.setOnClickListener { dialog.dismiss() }

        btnSimpan.setOnClickListener {
            val aktivitas = etMapel.text.toString().trim()
            val waktu = etWaktu.text.toString().trim()
            val lokasi = etRuang.text.toString().trim()
            val hariTerpilih = spinnerHari.selectedItem.toString()

            if (aktivitas.isEmpty() || waktu.isEmpty() || lokasi.isEmpty()) {
                Toast.makeText(this, "Mohon lengkapi semua field!", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            if (jadwalLama == null) {
                val dataBaru = JadwalData(
                    waktu = waktu, mapel = aktivitas, ruang = lokasi,
                    ikon = "📚", bgTimeRes = warnaDipilih, isCompleted = false
                )
                dbHelper.insertJadwal(dataBaru, hariTerpilih)
                Toast.makeText(this, "Jadwal berhasil ditambahkan!", Toast.LENGTH_SHORT).show()
            } else {
                val dataUpdate = JadwalData(
                    id = jadwalLama.id, waktu = waktu, mapel = aktivitas,
                    ruang = lokasi, ikon = jadwalLama.ikon, bgTimeRes = warnaDipilih,
                    isCompleted = jadwalLama.isCompleted
                )
                dbHelper.updateJadwal(dataUpdate, hariTerpilih)
                Toast.makeText(this, "Jadwal berhasil diperbarui!", Toast.LENGTH_SHORT).show()
            }

            muatDataDariDatabase()
            dialog.dismiss()
        }

        dialog.show()
    }

    private fun tampilkanDialogHapus(data: JadwalData) {
        AlertDialog.Builder(this)
            .setTitle("Hapus Jadwal")
            .setMessage("Hapus jadwal '${data.mapel}'?")
            .setPositiveButton("Ya") { dialog, _ ->
                dbHelper.deleteJadwal(data.id)
                muatDataDariDatabase()
                Toast.makeText(this, "Jadwal dihapus", Toast.LENGTH_SHORT).show()
                dialog.dismiss()
            }
            .setNegativeButton("Tidak") { dialog, _ -> dialog.dismiss() }
            .show()
    }

    private fun setInitialColorHighlight(b: ImageView?, p: ImageView?, g: ImageView?, o: ImageView?, pi: ImageView?) {
        val target = when(warnaDipilih) {
            R.drawable.bg_time_purple -> p
            R.drawable.bg_time_green -> g
            R.drawable.bg_time_orange -> o
            R.drawable.bg_time_pink -> pi
            else -> b
        }
        if (b != null && p != null && g != null && o != null && pi != null && target != null) {
            highlightSelectedColor(b, p, g, o, pi, target)
        }
    }

    private fun highlightSelectedColor(
        blue: ImageView, purple: ImageView, green: ImageView,
        orange: ImageView, pink: ImageView, selected: ImageView
    ) {
        val allColors = listOf(blue, purple, green, orange, pink)
        allColors.forEach { view -> view.foreground = ContextCompat.getDrawable(this, R.drawable.bg_color_circle) }
        selected.foreground = ContextCompat.getDrawable(this, R.drawable.bg_color_circle_selected)
    }
}