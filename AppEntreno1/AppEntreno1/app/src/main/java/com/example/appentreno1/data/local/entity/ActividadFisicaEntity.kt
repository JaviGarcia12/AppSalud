// app/src/main/java/com/example/appentreno1/data/local/entity/ActividadFisicaEntity.kt

package com.example.appentreno1.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.appentreno1.data.model.ActivityType

/**
 * Entidad que representa una sesión de actividad física:
 *  - id: Long autogenerado
 *  - pasos: Int
 *  - fecha: timestamp en ms
 *  - type: ActivityType (enum; necesita TypeConverter)
 *  - durationMs: duración en ms
 *  - pulsaciones: Int
 */
@Entity(tableName = "actividad_fisica")
data class ActividadFisicaEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val pasos: Int,
    val fecha: Long,
    val type: ActivityType,   // enum con TypeConverter
    val durationMs: Long,     // duración en milisegundos
    val pulsaciones: Int
)
