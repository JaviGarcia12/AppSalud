// app/src/main/java/com/example/appentreno1/ui/adapter/ComidasAdapter.kt
package com.example.appentreno1.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.appentreno1.data.local.entity.ComidaEntity
import com.example.appentreno1.databinding.ItemComidaBinding
import java.text.SimpleDateFormat
import java.util.*

class ComidasAdapter(
    private val onDelete: (ComidaEntity) -> Unit
) : ListAdapter<ComidaEntity, ComidasAdapter.ComidaViewHolder>(ComidaDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): ComidaViewHolder {
        val binding = ItemComidaBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return ComidaViewHolder(binding, onDelete)
    }

    override fun onBindViewHolder(holder: ComidaViewHolder, position: Int) {
        holder.bind(getItem(position))
    }

    class ComidaViewHolder(
        private val binding: ItemComidaBinding,
        private val onDelete: (ComidaEntity) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(entidad: ComidaEntity) {
            binding.tvDishName.text = entidad.dishName
            val textoMacros =
                "Cal: ${entidad.calories.toInt()}  Carb: ${entidad.carbohydrates.toInt()}g  " +
                        "Prot: ${entidad.protein.toInt()}g  Fat: ${entidad.fat.toInt()}g"
            binding.tvMacros.text = textoMacros

            val formatter = SimpleDateFormat("HH:mm", Locale.getDefault())
            binding.tvHora.text = formatter.format(Date(entidad.timestamp))

            binding.btnDelete.setOnClickListener {
                onDelete(entidad)
            }
        }
    }
}

private class ComidaDiffCallback : DiffUtil.ItemCallback<ComidaEntity>() {
    override fun areItemsTheSame(oldItem: ComidaEntity, newItem: ComidaEntity): Boolean {
        return oldItem.id == newItem.id
    }

    override fun areContentsTheSame(oldItem: ComidaEntity, newItem: ComidaEntity): Boolean {
        return oldItem == newItem
    }
}
