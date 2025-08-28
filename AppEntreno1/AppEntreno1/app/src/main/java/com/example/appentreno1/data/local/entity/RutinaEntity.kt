package com.example.appentreno1.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "rutina")
data class RutinaEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val nombre: String,
    val esPlantilla: Boolean,         // true si es predefinida
    val fechaCreacion: Long = System.currentTimeMillis(),
)
