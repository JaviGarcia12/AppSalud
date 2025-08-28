// app/src/main/java/com/example/appentreno1/data/local/entity/RestingHeartRateEntity.kt

package com.example.appentreno1.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "resting_heart_rate")
data class RestingHeartRateEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,

    val bpm: Int,
    val timestamp: Long
)
