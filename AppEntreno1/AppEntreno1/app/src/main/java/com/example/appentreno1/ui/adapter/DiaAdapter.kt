// app/src/main/java/com/example/appentreno1/ui/adapter/DiaAdapter.kt
package com.example.appentreno1.ui.adapter

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.appentreno1.R
import com.example.appentreno1.data.local.entity.DiaEntity

/**
 * Este adapter recibe dos callbacks:
 *  - onClick: se ejecuta cuando se pulsa el ítem (para navegar)
 *  - onDelete: se usará en swipe-to-delete (para eliminar)
 */
class DiaAdapter(
    private val onClick: (DiaEntity) -> Unit,
    private val onDelete: (DiaEntity) -> Unit
) : ListAdapter<DiaEntity, DiaAdapter.DiaViewHolder>(DIFF) {

    companion object {
        private val DIFF = object : DiffUtil.ItemCallback<DiaEntity>() {
            override fun areItemsTheSame(old: DiaEntity, new: DiaEntity) = old.id == new.id
            override fun areContentsTheSame(old: DiaEntity, new: DiaEntity) = old == new
        }
    }

    inner class DiaViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val tvNombre: TextView = itemView.findViewById(R.id.tvNombreDia)

        fun bind(dia: DiaEntity) {
            tvNombre.text = dia.nombre
            // Al pulsar el ítem, llamamos a onClick(dia)
            itemView.setOnClickListener {
                onClick(dia)
            }
        }
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): DiaViewHolder {
        val v = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_dia, parent, false)
        return DiaViewHolder(v)
    }

    override fun onBindViewHolder(holder: DiaViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    /** Exponer un método público para borrar desde swipe (lo usará el Fragment) */
    fun deleteAt(position: Int) {
        val diaABorrar = currentList[position]
        onDelete(diaABorrar)
    }
}
