// app/src/main/java/com/example/appentreno1/ui/nutricion/ComidasHoyAdapter.kt
package com.example.appentreno1.ui.nutricion

import android.graphics.BitmapFactory
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.appentreno1.R
import com.example.appentreno1.data.local.entity.ComidaEntity
import com.example.appentreno1.databinding.ItemComidaBinding
import java.text.SimpleDateFormat
import java.util.*

class ComidasHoyAdapter(
    private val onDelete: (ComidaEntity) -> Unit
) : ListAdapter<ComidaEntity, ComidasHoyAdapter.ComidaViewHolder>(ComidaDiffCallback()) {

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

    inner class ComidaViewHolder(
        private val binding: ItemComidaBinding,
        private val onDelete: (ComidaEntity) -> Unit
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(entidad: ComidaEntity) {
            // Nombre del plato
            binding.tvDishName.text = entidad.dishName

            // Macros
            val textoMacros =
                "Cal: ${entidad.calories.toInt()}  Carb: ${entidad.carbohydrates.toInt()}g  " +
                        "Prot: ${entidad.protein.toInt()}g  Fat: ${entidad.fat.toInt()}g"
            binding.tvMacros.text = textoMacros

            // Hora (HH:mm)
            val formatter = SimpleDateFormat("HH:mm", Locale.getDefault())
            binding.tvHora.text = formatter.format(Date(entidad.timestamp))

            // Cargar foto si existe photoPath
            val fotoRuta = entidad.photoPath
            if (!fotoRuta.isNullOrEmpty()) {
                // Decodifica el fichero y lo asigna al ImageView
                val bmp = BitmapFactory.decodeFile(fotoRuta)
                if (bmp != null) {
                    binding.ivFoto.setImageBitmap(bmp)
                } else {
                    // Si no existe el fichero, mostramos placeholder gris
                    binding.ivFoto.setImageResource(R.color.gray_300)
                }
            } else {
                // Si no hay foto, usamos placeholder
                binding.ivFoto.setImageResource(R.color.gray_300)
            }

            // Botón Eliminar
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
