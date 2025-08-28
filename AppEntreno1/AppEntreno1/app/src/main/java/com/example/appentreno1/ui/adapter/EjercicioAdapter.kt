// app/src/main/java/com/example/appentreno1/ui/adapter/EjercicioAdapter.kt
package com.example.appentreno1.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.appentreno1.R
import com.example.appentreno1.data.local.entity.EjercicioEntity

/**
 * Adapter para mostrar cada EjercicioEntity en el RecyclerView de EjerciciosFragment.
 *
 * @param onClick   Callback que se invoca cuando se toca un ejercicio (para navegar a SeriesFragment).
 * @param onDelete  Callback que se invoca cuando se quiere eliminar el ejercicio (Swipe-to-delete).
 */
class EjercicioAdapter(
    private val onClick: (EjercicioEntity) -> Unit,
    private val onDelete: (EjercicioEntity) -> Unit
) : ListAdapter<EjercicioEntity, EjercicioAdapter.EjercicioViewHolder>(DIFF) {

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<EjercicioEntity>() {
            override fun areItemsTheSame(oldItem: EjercicioEntity, newItem: EjercicioEntity) =
                oldItem.id == newItem.id

            override fun areContentsTheSame(oldItem: EjercicioEntity, newItem: EjercicioEntity) =
                oldItem == newItem
        }
    }

    inner class EjercicioViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        // Este TextView debe existir en item_ejercicio.xml
        private val tvNombre: TextView = itemView.findViewById(R.id.tvNombreEjercicio)

        fun bind(ejercicio: EjercicioEntity) {
            // Aquí ponemos solo "nombre", no todo el objeto -> evita que aparezca "EjercicioEntity(...)"
            tvNombre.text = ejercicio.nombre

            // Click normal: pasa el ejercicio al callback
            itemView.setOnClickListener {
                onClick(ejercicio)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): EjercicioViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_ejercicio, parent, false)
        return EjercicioViewHolder(view)
    }

    override fun onBindViewHolder(holder: EjercicioViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    /** Si implementas swipe-to-delete, puedes invocar onDelete desde aquí. */
    fun deleteAt(position: Int) {
        val ejercicioABorrar = currentList[position]
        onDelete(ejercicioABorrar)
    }
}
