// app/src/main/java/com/example/appentreno1/data/local/entity/HeartRateEntity.kt
package com.example.appentreno1.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "heart_rate_table")
data class HeartRateEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val fechaTimestamp: Long,   // cuándo se registró
    val bpm: Int                // valor de pulsaciones en reposo
)
