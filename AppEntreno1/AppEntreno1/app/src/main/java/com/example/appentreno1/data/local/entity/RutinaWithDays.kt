package com.example.appentreno1.data.local.entity

import androidx.room.Embedded
import androidx.room.Relation

data class RutinaWithDays(
    @Embedded
    val rutina: RutinaEntity,

    @Relation(
        parentColumn = "id",
        entityColumn = "rutinaId"
    )
    val dias: List<DiaEntity>
)
