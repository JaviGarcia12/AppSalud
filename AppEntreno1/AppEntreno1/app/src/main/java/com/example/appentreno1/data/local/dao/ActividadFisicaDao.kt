package com.example.appentreno1.data.local.dao

import androidx.room.*
import com.example.appentreno1.data.local.entity.ActividadFisicaEntity

@Dao
interface ActividadFisicaDao {

    /** Inserta una sesión y devuelve su ID generado */
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertActividad(activity: ActividadFisicaEntity): Long

    /** Borra una sesión concreta */
    @Delete
    suspend fun deleteActividad(activity: ActividadFisicaEntity)

    /** Obtiene todas las sesiones de la semana (para el BarChart) */
    @Query("""
        SELECT *
        FROM actividad_fisica
        WHERE fecha BETWEEN :startOfWeek AND :endOfWeek
        ORDER BY fecha
    """)
    suspend fun getActividadesEntre(
        startOfWeek: Long,
        endOfWeek: Long
    ): List<ActividadFisicaEntity>

    /** Obtiene las sesiones de hoy (inicio de día a fin de día) */
    @Query("""
        SELECT *
        FROM actividad_fisica
        WHERE fecha BETWEEN :startOfDay AND :endOfDay
        ORDER BY fecha
    """)
    suspend fun getActividadesHoy(
        startOfDay: Long,
        endOfDay: Long
    ): List<ActividadFisicaEntity>
}
