// app/src/main/java/com/example/appentreno1/data/local/dao/RestingHeartRateDao.kt
package com.example.appentreno1.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.appentreno1.data.local.entity.RestingHeartRateEntity

@Dao
interface RestingHeartRateDao {
    @Insert
    suspend fun insert(rhr: RestingHeartRateEntity)

    // Tomar los últimos N días para calcular promedio
    @Query("""
        SELECT bpm 
        FROM resting_heart_rate 
        WHERE timestamp BETWEEN :startTime AND :endTime
        ORDER BY timestamp DESC
        LIMIT :limit
    """)
    suspend fun getLastNDays(
        startTime: Long,
        endTime: Long,
        limit: Int
    ): List<Int>
}
