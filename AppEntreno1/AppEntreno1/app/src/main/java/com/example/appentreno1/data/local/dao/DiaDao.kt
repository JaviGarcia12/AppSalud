package com.example.appentreno1.data.local.dao

import androidx.room.*
import com.example.appentreno1.data.local.entity.DiaEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface DiaDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertDia(dia: DiaEntity): Long

    @Query("SELECT * FROM dia WHERE rutinaId = :rutinaId ORDER BY id ASC")
    fun getDiasPorRutina(rutinaId: Long): Flow<List<DiaEntity>>

    @Delete
    suspend fun deleteDia(dia: DiaEntity)
}
