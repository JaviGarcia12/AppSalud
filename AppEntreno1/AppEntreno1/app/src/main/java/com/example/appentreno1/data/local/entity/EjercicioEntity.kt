// app/src/main/java/com/example/appentreno1/data/local/entity/EjercicioEntity.kt
package com.example.appentreno1.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "ejercicio_table",
    foreignKeys = [
        // Asegúrate de que DiaEntity exista (sino quita esta sección:
        ForeignKey(
            entity = DiaEntity::class,
            parentColumns = ["id"],
            childColumns = ["diaId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [
        // Índice en la columna diaId porque es foreign key
        Index("diaId")
    ]
)
data class EjercicioEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val nombre: String,
    val diaId: Long
)
