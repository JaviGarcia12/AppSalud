// app/src/main/java/com/example/appentreno1/utils/FechaUtils.kt
package com.example.appentreno1.utils

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Calendar

object FechaUtils {

    // Formato ISO “yyyy-MM-dd”
    private val formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd")

    /** Convierte un LocalDate → String con el formato indicado. */
    fun formatearLocalDate(fecha: LocalDate): String =
        fecha.format(formatter)

    /** Parsea un String con formato “yyyy-MM-dd” → LocalDate. */
    fun parsearFecha(fechaString: String): LocalDate =
        LocalDate.parse(fechaString, formatter)

    /** Timestamp (ms) del inicio de hoy o del día del timestamp pasado. */
    fun getStartOfDay(timestamp: Long = System.currentTimeMillis()): Long =
        Calendar.getInstance().apply {
            timeInMillis = timestamp
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis

    /** Timestamp (ms) del final de hoy o del día del timestamp pasado. */
    fun getEndOfDay(timestamp: Long = System.currentTimeMillis()): Long =
        Calendar.getInstance().apply {
            timeInMillis = timestamp
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 59)
            set(Calendar.MILLISECOND, 999)
        }.timeInMillis
}
