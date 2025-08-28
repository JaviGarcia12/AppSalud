// app/src/main/java/com/example/appentreno1/ui/adapter/EntrenoAdapter.kt
package com.example.appentreno1.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.appentreno1.R
import com.example.appentreno1.data.local.entity.EjercicioEntity

class EntrenoAdapter(
    private val ejercicios: List<EjercicioEntity>,
    private val recomendaciones: Map<Long, String>?,
    private val onClickEjercicio: (EjercicioEntity) -> Unit
) : RecyclerView.Adapter<EntrenoAdapter.EjercicioViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EjercicioViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_ejercicio, parent, false)
        return EjercicioViewHolder(view)
    }

    override fun onBindViewHolder(holder: EjercicioViewHolder, position: Int) {
        val ejercicio = ejercicios[position]
        val recText = recomendaciones?.get(ejercicio.id)
        holder.bind(ejercicio, recText)
        holder.itemView.setOnClickListener { onClickEjercicio(ejercicio) }
    }

    override fun getItemCount(): Int = ejercicios.size

    class EjercicioViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvNombre = itemView.findViewById<TextView>(R.id.tvNombreEjercicio)
        private val tvRecomendacion = itemView.findViewById<TextView>(R.id.tvRecomendacionEj)

        fun bind(ejercicio: EjercicioEntity, recomendacion: String?) {
            tvNombre.text = ejercicio.nombre
            tvRecomendacion.text = recomendacion ?: "Cargando…"
        }
    }
}
