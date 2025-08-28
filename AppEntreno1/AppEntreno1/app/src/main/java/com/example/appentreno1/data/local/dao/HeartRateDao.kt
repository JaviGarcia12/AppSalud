// app/src/main/java/com/example/appentreno1/data/local/dao/HeartRateDao.kt
package com.example.appentreno1.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.appentreno1.data.local.entity.HeartRateEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface HeartRateDao {

    // Flujo con últimas lecturas de FC (ordenadas descendente)
    @Query("SELECT * FROM heart_rate_table ORDER BY fechaTimestamp DESC")
    fun getAllHeartRates(): Flow<List<HeartRateEntity>>

    @Insert
    suspend fun insertHeartRate(hr: HeartRateEntity): Long

    // Promedio de FC en reposo entre dos timestamps
    @Query("""
        SELECT AVG(bpm) 
        FROM heart_rate_table 
        WHERE fechaTimestamp BETWEEN :inicio AND :fin
    """)
    suspend fun getAverageHRBetween(inicio: Long, fin: Long): Float?
}
