package com.example.appentreno1.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.appentreno1.data.local.entity.ActivitySampleEntity
import com.example.appentreno1.data.model.ActivityType

@Dao
interface ActivitySampleDao {
    @Insert
    suspend fun insertSample(sample: ActivitySampleEntity)

    /** Conteos de tipos entre dos fechas */
    @Query(
        """
        SELECT type, COUNT(*) as count
        FROM activity_sample
        WHERE timestamp BETWEEN :startOfWeek AND :endOfWeek
        GROUP BY type
        """
    )
    suspend fun getCountsBetween(
        startOfWeek: Long,
        endOfWeek: Long
    ): List<ActivityCount>

    data class ActivityCount(
        val type: ActivityType,
        val count: Int
    )
}
