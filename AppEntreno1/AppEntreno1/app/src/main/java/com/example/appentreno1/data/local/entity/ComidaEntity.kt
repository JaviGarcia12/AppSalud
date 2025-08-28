// app/src/main/java/com/example/appentreno1/data/local/entity/ComidaEntity.kt
package com.example.appentreno1.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "comida_entity")
data class ComidaEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val dishName: String,
    val calories: Double,
    val carbohydrates: Double,
    val protein: Double,
    val fat: Double,
    val timestamp: Long = System.currentTimeMillis(),
    val photoPath: String? = null
)
