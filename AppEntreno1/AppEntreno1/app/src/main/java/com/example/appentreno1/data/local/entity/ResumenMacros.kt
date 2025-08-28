package com.example.appentreno1.data.local.entity

import androidx.room.ColumnInfo

/**
 * Clase para mapear el resultado de la consulta de resumen de macros.
 * La consulta SUM(…) devuelve un único row con columnas totalCal, totalCarb, totalProt, totalGras.
 */
data class ResumenMacros(
    @ColumnInfo(name = "totalCal") val totalCal: Double?,
    @ColumnInfo(name = "totalCarb") val totalCarb: Double?,
    @ColumnInfo(name = "totalProt") val totalProt: Double?,
    @ColumnInfo(name = "totalGras") val totalGras: Double?
)
