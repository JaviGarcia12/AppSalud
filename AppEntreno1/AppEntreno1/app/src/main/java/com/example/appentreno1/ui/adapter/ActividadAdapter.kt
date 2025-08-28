package com.example.appentreno1.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.appentreno1.R
import com.example.appentreno1.data.local.entity.ActividadFisicaEntity
import java.text.SimpleDateFormat
import java.util.*

/**
 * Adapter para mostrar ActividadFisicaEntity.
 * Corregido: no se asigna un Long directamente a un TextView; se convierte a String.
 */
class ActividadAdapter(
    private val onClick: (ActividadFisicaEntity) -> Unit
) : ListAdapter<ActividadFisicaEntity, ActividadAdapter.ActividadViewHolder>(DIFF) {

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<ActividadFisicaEntity>() {
            override fun areItemsTheSame(
                oldItem: ActividadFisicaEntity,
                newItem: ActividadFisicaEntity
            ) = oldItem.id == newItem.id

            override fun areContentsTheSame(
                oldItem: ActividadFisicaEntity,
                newItem: ActividadFisicaEntity
            ) = oldItem == newItem
        }
    }

    inner class ActividadViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvFecha: TextView = itemView.findViewById(R.id.tvFechaActividad)
        private val tvPasos: TextView = itemView.findViewById(R.id.tvPasos)
        private val tvPulsaciones: TextView = itemView.findViewById(R.id.tvPulsaciones)

        fun bind(actividad: ActividadFisicaEntity) {
            // Convertimos el timestamp (Long) a String legible
            val sdf = SimpleDateFormat("dd/MM/yyyy HH:mm", Locale.getDefault())
            val fechaStr = sdf.format(Date(actividad.fecha))
            tvFecha.text = fechaStr

            // Los pasos y pulsaciones son Int, se concatenan a String
            tvPasos.text = "Pasos: ${actividad.pasos}"
            tvPulsaciones.text = "Pulso: ${actividad.pulsaciones}"

            itemView.setOnClickListener {
                onClick(actividad)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ActividadViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_actividad_fisica, parent, false)
        return ActividadViewHolder(view)
    }

    override fun onBindViewHolder(holder: ActividadViewHolder, position: Int) {
        holder.bind(getItem(position))
    }
}
