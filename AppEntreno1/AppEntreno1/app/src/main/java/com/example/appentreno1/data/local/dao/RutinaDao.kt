package com.example.appentreno1.data.local.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.example.appentreno1.data.local.entity.RutinaEntity
import com.example.appentreno1.data.local.entity.RutinaWithDays
import kotlinx.coroutines.flow.Flow

@Dao
interface RutinaDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRutina(rutina: RutinaEntity): Long

    @Query("SELECT * FROM rutina ORDER BY fechaCreacion DESC")
    fun getAllRutinas(): Flow<List<RutinaEntity>>

    @Query("SELECT COUNT(*) FROM rutina")
    suspend fun countRutinas(): Int

    @Delete
    suspend fun deleteRutina(rutina: RutinaEntity)

    @Query("SELECT * FROM rutina WHERE id = :rutinaId LIMIT 1")
    suspend fun getRutinaPorId(rutinaId: Long): RutinaEntity?

    @Transaction
    @Query("SELECT * FROM rutina WHERE id = :rutinaId")
    fun getRutinaWithDays(rutinaId: Long): LiveData<RutinaWithDays>
}
