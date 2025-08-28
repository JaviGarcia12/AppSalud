// app/src/main/java/com/example/appentreno1/ui/adapter/SerieAdapter.kt
package com.example.appentreno1.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.example.appentreno1.R
import com.example.appentreno1.data.local.entity.SerieEntity

class SerieAdapter(
    private val onLongClick: (SerieEntity) -> Unit,
    private val onDelete: (SerieEntity) -> Unit
) : RecyclerView.Adapter<SerieAdapter.SerieViewHolder>() {

    private val _lista = mutableListOf<SerieEntity>()
    val currentList: List<SerieEntity> get() = _lista

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): SerieViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_serie, parent, false)
        return SerieViewHolder(view)
    }

    override fun onBindViewHolder(holder: SerieViewHolder, position: Int) {
        val serie = _lista[position]
        holder.bind(serie)
    }

    override fun getItemCount(): Int = _lista.size

    fun submitList(nuevaLista: List<SerieEntity>) {
        _lista.clear()
        _lista.addAll(nuevaLista)
        notifyDataSetChanged()
    }

    inner class SerieViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvPeso: TextView = itemView.findViewById(R.id.tvPesoSerie)
        private val tvReps: TextView = itemView.findViewById(R.id.tvRepsSerie)
        private val tvIntensidad: TextView = itemView.findViewById(R.id.tvIntensidadSerie)

        fun bind(serie: SerieEntity) {
            tvPeso.text = "Peso: ${serie.peso} kg"
            tvReps.text = "Reps: ${serie.repeticiones}"
            tvIntensidad.text = "Intensidad: ${serie.intensidad}"

            // Al hacer LONG click en el item, llamamos a onLongClick(serie)
            itemView.setOnLongClickListener {
                onLongClick(serie)
                true
            }

            // Por ejemplo, podrías tener un botón de “Eliminar” en el item (no obligatorio).
            // Si en `item_serie.xml` defines un ImageButton con id `btnEliminarSerie`:
            // val btnEliminar = itemView.findViewById<ImageButton>(R.id.btnEliminarSerie)
            // btnEliminar.setOnClickListener { onDelete(serie) }
        }
    }
}
