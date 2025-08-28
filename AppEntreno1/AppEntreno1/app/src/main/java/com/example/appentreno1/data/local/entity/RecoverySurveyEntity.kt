// app/src/main/java/com/example/appentreno1/data/local/entity/RecoverySurveyEntity.kt
package com.example.appentreno1.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "recovery_survey_table")
data class RecoverySurveyEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0L,
    val nivelRecuperacion: Int,
    val timestamp: Long
)
