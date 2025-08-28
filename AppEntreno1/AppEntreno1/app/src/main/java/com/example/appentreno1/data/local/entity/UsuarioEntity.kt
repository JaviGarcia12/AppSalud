// app/src/main/java/com/example/appentreno1/data/local/entity/UsuarioEntity.kt
package com.example.appentreno1.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "usuario_entity")
data class UsuarioEntity(
    @PrimaryKey val id: Int = 1,

    // Peso y altura del usuario
    val peso: Double,
    val altura: Int,

    // Nuevo campo “sexo” ("H" ó "M")
    val sexo: String,

    // Nuevo campo “nivelActividadIndex” (índice de Spinner, 0..4)
    val nivelActividadIndex: Int,

    // Nuevo campo “objetivoCalorico” ("Mantener"/"Perder"/"Ganar")
    val objetivoCalorico: String
)
