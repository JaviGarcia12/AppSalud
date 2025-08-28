// app/src/main/java/com/example/appentreno1/data/local/dao/SerieDao.kt
package com.example.appentreno1.data.local.dao

import androidx.room.*
import com.example.appentreno1.data.local.entity.SerieEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SerieDao {

    /**
     * 1) Obtener todas las series de un ejercicio (lista plana).
     */
    @Query("SELECT * FROM serie_table WHERE ejercicioId = :ejercicioId ORDER BY id ASC")
    suspend fun getAllSeriesForExercise(ejercicioId: Long): List<SerieEntity>

    /**
     * 2) Flow para observar series desde la UI, si es necesario.
     */
    @Query("SELECT * FROM serie_table WHERE ejercicioId = :ejercicioId ORDER BY id ASC")
    fun getSeriesPorEjercicio(ejercicioId: Long): Flow<List<SerieEntity>>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertSerie(serie: SerieEntity): Long

    @Update
    suspend fun updateSerie(serie: SerieEntity)

    @Delete
    suspend fun deleteSerie(serie: SerieEntity)

    /**
     * 3) Obtener el peso máximo en un intervalo para un ejercicio dado.
     *    Hacemos JOIN entre serie_table y dia, usando s.diaId = d.id.
     */
    @Query("""
        SELECT MAX(s.peso)
        FROM serie_table AS s
        INNER JOIN dia AS d ON s.diaId = d.id
        WHERE s.ejercicioId = :ejercicioId
          AND d.fechaTimestamp BETWEEN :startTimestamp AND :endTimestamp
    """)
    suspend fun getMaxPesoForExerciseBetween(
        ejercicioId: Long,
        startTimestamp: Long,
        endTimestamp: Long
    ): Double?

    /**
     * 4) Obtener la repetición máxima en un intervalo para un ejercicio.
     */
    @Query("""
        SELECT MAX(s.repeticiones)
        FROM serie_table AS s
        INNER JOIN dia AS d ON s.diaId = d.id
        WHERE s.ejercicioId = :ejercicioId
          AND d.fechaTimestamp BETWEEN :startTimestamp AND :endTimestamp
    """)
    suspend fun getMaxRepsForExerciseBetween(
        ejercicioId: Long,
        startTimestamp: Long,
        endTimestamp: Long
    ): Int?

    /**
     * 5) Obtener series con fecha para un ejercicio entre dos timestamps.
     */
    @Query("""
        SELECT 
            s.id             AS id,
            s.ejercicioId    AS ejercicioId,
            s.diaId          AS diaId,
            s.peso           AS peso,
            s.repeticiones   AS repeticiones,
            s.intensidad     AS intensidad,
            d.fechaTimestamp AS fechaTimestamp
        FROM serie_table AS s
        INNER JOIN dia AS d ON s.diaId = d.id
        WHERE
            s.ejercicioId = :ejercicioId
            AND d.fechaTimestamp BETWEEN :startTimestamp AND :endTimestamp
    """)
    suspend fun getSeriesWithDateForExerciseBetween(
        ejercicioId: Long,
        startTimestamp: Long,
        endTimestamp: Long
    ): List<SerieConFecha>

    /**
     * 6) Clase auxiliar para getSeriesWithDateForExerciseBetween.
     */
    data class SerieConFecha(
        val id: Long,
        val ejercicioId: Long,
        val diaId: Long,
        val peso: Double,
        val repeticiones: Int,
        val intensidad: String,
        val fechaTimestamp: Long
    )
}
