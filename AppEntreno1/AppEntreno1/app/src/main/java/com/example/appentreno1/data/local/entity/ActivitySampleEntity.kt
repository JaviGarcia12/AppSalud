package com.example.appentreno1.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.appentreno1.data.model.ActivityType

/**
 * Cada vez que captures una muestra de actividad (p.ej. cada minuto),
 * insertas un registro en esta tabla.
 */
@Entity(tableName = "activity_sample")
data class ActivitySampleEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,

    val type: ActivityType,
    val timestamp: Long
)