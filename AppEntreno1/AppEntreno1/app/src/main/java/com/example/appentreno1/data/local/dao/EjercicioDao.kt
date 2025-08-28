// app/src/main/java/com/example/appentreno1/data/local/dao/EjercicioDao.kt
package com.example.appentreno1.data.local.dao

import androidx.room.*
import com.example.appentreno1.data.local.entity.EjercicioEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface EjercicioDao {

    /**
     * Ahora devolvemos Flow<List<EjercicioEntity>> para que tu repositorio
     * siga llamando a getEjerciciosPorDia(...) sin cambiar nombre ni parámetros.
     */
    @Query("SELECT * FROM ejercicio_table WHERE diaId = :diaId")
    fun getEjerciciosPorDia(diaId: Long): Flow<List<EjercicioEntity>>

    @Query("""
        SELECT COUNT(DISTINCT diaId)
        FROM ejercicio_table
        WHERE diaId BETWEEN :start AND :end
    """)
    suspend fun countDiasConEjercicioEntre(start: Long, end: Long): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEjercicio(ejercicio: EjercicioEntity): Long

    @Delete
    suspend fun deleteEjercicio(ejercicio: EjercicioEntity)

    @Query("SELECT * FROM ejercicio_table ORDER BY id ASC")
    fun getAllEjercicios(): Flow<List<EjercicioEntity>>


}
