// app/src/main/java/com/example/appentreno1/data/local/entity/SerieEntity.kt
package com.example.appentreno1.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "serie_table",
    foreignKeys = [
        ForeignKey(
            entity = EjercicioEntity::class,
            parentColumns = ["id"],
            childColumns = ["ejercicioId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        // Índice en ejercicioId y en diaId para acelerar búsquedas
        Index("ejercicioId"),
        Index("diaId")
    ]
)
data class SerieEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,

    // ID del ejercicio al que pertenece esta serie
    val ejercicioId: Long,

    // <<< Nuevo campo diaId para poder hacer join con dia_table
    val diaId: Long,

    val peso: Float,
    val repeticiones: Int,
    val intensidad: String
)
