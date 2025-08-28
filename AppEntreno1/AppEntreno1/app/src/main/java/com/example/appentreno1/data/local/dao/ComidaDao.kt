// app/src/main/java/com/example/appentreno1/data/local/dao/ComidaDao.kt
package com.example.appentreno1.data.local.dao

import androidx.room.*
import com.example.appentreno1.data.local.entity.ComidaEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface ComidaDao {

    @Query("SELECT * FROM comida_entity")
    fun getAllComidas(): Flow<List<ComidaEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertComida(comida: ComidaEntity): Long

    @Delete
    suspend fun deleteComida(comida: ComidaEntity)

    @Query("SELECT * FROM comida_entity WHERE timestamp BETWEEN :start AND :end")
    fun getComidasEntreTimestamps(start: Long, end: Long): Flow<List<ComidaEntity>>

    // ==========================================
    // NUEVO: contar días únicos con comida entre X
    // ==========================================
    @Query("""
        SELECT COUNT(DISTINCT (timestamp / 86400000))
        FROM comida_entity
        WHERE timestamp BETWEEN :start AND :end
    """)
    suspend fun countDiasConComidaEntre(start: Long, end: Long): Int
}
