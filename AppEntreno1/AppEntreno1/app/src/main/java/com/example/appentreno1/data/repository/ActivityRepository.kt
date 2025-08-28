// app/src/main/java/com/example/appentreno1/data/repository/ActivityRepository.kt
package com.example.appentreno1.data.repository

import com.example.appentreno1.data.local.dao.ActivitySampleDao
import com.example.appentreno1.data.local.entity.ActivitySampleEntity
import com.example.appentreno1.data.model.ActivityType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ActivityRepository @Inject constructor(
    private val dao: ActivitySampleDao
) {
    suspend fun insertSample(type: ActivityType, timestamp: Long) = withContext(Dispatchers.IO) {
        dao.insertSample(ActivitySampleEntity(timestamp = timestamp, type = type))
    }

    suspend fun getWeeklyActivityCounts(startOfWeek: Long, endOfWeek: Long): Map<ActivityType, Int> =
        withContext(Dispatchers.IO) {
            val rawList = dao.getCountsBetween(startOfWeek, endOfWeek)
            // Convertimos la lista a Map
            rawList.associate { it.type to it.count }
        }
}
