package com.example.studymate

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class JadwalAdapter(
    private var list: List<JadwalData>,
    private val listener: OnJadwalClickListener
) : RecyclerView.Adapter<JadwalAdapter.ViewHolder>() {

    interface OnJadwalClickListener {
        fun onEditClick(data: JadwalData)
        fun onDeleteClick(data: JadwalData)
        fun onStatusChange(data: JadwalData, isChecked: Boolean)
    }

    class ViewHolder(view: View) : RecyclerView.ViewHolder(view) {
        val tvWaktu: TextView = view.findViewById(R.id.tvWaktu)
        val tvMapel: TextView = view.findViewById(R.id.tvMapel)
        val tvRuang: TextView = view.findViewById(R.id.tvRuang)
        val tvIkon: TextView = view.findViewById(R.id.tvIkon)
        val btnEditJadwal: ImageView = view.findViewById(R.id.btnEditJadwal) // Terhubung ke ID baru di XML
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ViewHolder {
        val view = LayoutInflater.from(parent.context).inflate(R.layout.item_jadwal, parent, false)
        return ViewHolder(view)
    }

    override fun onBindViewHolder(holder: ViewHolder, position: Int) {
        val data = list[position]
        holder.tvWaktu.text = data.waktu
        holder.tvMapel.text = data.mapel
        holder.tvRuang.text = data.ruang
        holder.tvIkon.text = data.ikon
        holder.tvWaktu.setBackgroundResource(data.bgTimeRes)

        // Ketika tombol menu dots bulat panah diklik
        holder.btnEditJadwal.setOnClickListener {
            listener.onEditClick(data)
        }
    }

    override fun getItemCount(): Int = list.size

    fun updateData(newData: List<JadwalData>) {
        this.list = newData
        notifyDataSetChanged()
    }
}