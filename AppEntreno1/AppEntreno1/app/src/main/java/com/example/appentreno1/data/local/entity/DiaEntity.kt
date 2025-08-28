package com.example.appentreno1.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "dia")
data class DiaEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val nombre: String,
    val fechaTimestamp: Long,
    val rutinaId: Long
)
