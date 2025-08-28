// app/src/main/java/com/example/appentreno1/data/local/entity/SuenoEntity.kt
package com.example.appentreno1.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "sueno")
data class SuenoEntity(
    @PrimaryKey val date: Long,   // usa ms normalizados al inicio del día
    val valor: Int                // 0..100
)
