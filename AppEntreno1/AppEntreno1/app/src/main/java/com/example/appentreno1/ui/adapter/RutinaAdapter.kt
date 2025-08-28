// app/src/main/java/com/example/appentreno1/ui/adapter/RutinaAdapter.kt
package com.example.appentreno1.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.appentreno1.R
import com.example.appentreno1.data.local.entity.RutinaEntity

/**
 * Adaptador para mostrar cada RutinaEntity en el RecyclerView de RutinasFragment.
 *
 * @param onClick   Callback que se invoca cuando se selecciona (toca) una rutina.
 * @param onDelete  Callback que se invoca cuando se borra una rutina (swipe-to-delete).
 */
class RutinaAdapter(
    private val onClick: (RutinaEntity) -> Unit,
    private val onDelete: (RutinaEntity) -> Unit
) : ListAdapter<RutinaEntity, RutinaAdapter.RutinaViewHolder>(DIFF) {

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<RutinaEntity>() {
            override fun areItemsTheSame(oldItem: RutinaEntity, newItem: RutinaEntity): Boolean {
                return oldItem.id == newItem.id
            }
            override fun areContentsTheSame(oldItem: RutinaEntity, newItem: RutinaEntity): Boolean {
                return oldItem == newItem
            }
        }
    }

    inner class RutinaViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvNombre = itemView.findViewById<TextView>(R.id.tvNombreRutina)
        private val tvDias = itemView.findViewById<TextView>(R.id.tvDiasRutina)
        private val tvFecha = itemView.findViewById<TextView>(R.id.tvFechaRutina)

        fun bind(rutina: RutinaEntity) {
            tvNombre.text = rutina.nombre

            // Por simplicidad, mostramos solo "X días" con un placeholder:
            // Si tienes la forma de contar días asociados, cámbialo aquí:
            tvDias.text = "0 días"

            // Formatear la fecha de creación a día/mes/año
            val fechaFormateada = java.text.SimpleDateFormat(
                "dd/MM/yyyy", java.util.Locale.getDefault()
            ).format(java.util.Date(rutina.fechaCreacion))
            tvFecha.text = "Creada: $fechaFormateada"

            // Click en la tarjeta entera
            itemView.setOnClickListener {
                onClick(rutina)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RutinaViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_rutina, parent, false)
        return RutinaViewHolder(view)
    }

    override fun onBindViewHolder(holder: RutinaViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    /**
     * Método auxiliar que el fragment usará en Swipe-to-delete:
     */
    fun deleteAt(position: Int) {
        val rutinaABorrar = currentList[position]
        onDelete(rutinaABorrar)
    }
}
