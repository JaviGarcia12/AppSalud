package com.example.appentreno1.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.appentreno1.R
import com.example.appentreno1.data.local.entity.SuenoEntity
import java.text.SimpleDateFormat
import java.util.*

class SleepEntryAdapter(
    private val onDelete: (SuenoEntity) -> Unit
) : ListAdapter<SuenoEntity, SleepEntryAdapter.SleepViewHolder>(DIFF) {

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<SuenoEntity>() {
            override fun areItemsTheSame(old: SuenoEntity, new: SuenoEntity) =
                old.date == new.date

            override fun areContentsTheSame(old: SuenoEntity, new: SuenoEntity) =
                old == new
        }
    }

    inner class SleepViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvFecha   = itemView.findViewById<TextView>(R.id.tvFechaSueno)
        private val tvCalidad = itemView.findViewById<TextView>(R.id.tvCalidadSueno)
        private val btnDelete = itemView.findViewById<ImageButton>(R.id.btnDeleteSueno)

        fun bind(entry: SuenoEntity) {
            val sdf = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
            tvFecha.text   = sdf.format(Date(entry.date))
            tvCalidad.text = "Calidad: ${entry.valor}/100"

            btnDelete.setOnClickListener {
                onDelete(entry)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SleepViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_sleep_entry, parent, false)
        return SleepViewHolder(view)
    }

    override fun onBindViewHolder(holder: SleepViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
}
