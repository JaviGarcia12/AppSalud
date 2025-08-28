// app/src/main/java/com/example/appentreno1/data/repository/HeartRateRepository.kt
package com.example.appentreno1.data.repository

import com.example.appentreno1.data.local.dao.RestingHeartRateDao
import com.example.appentreno1.data.local.entity.RestingHeartRateEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class HeartRateRepository @Inject constructor(
    private val dao: RestingHeartRateDao
) {
    suspend fun insertRhr(bpm: Int, timestamp: Long) = withContext(Dispatchers.IO) {
        dao.insert(RestingHeartRateEntity(timestamp = timestamp, bpm = bpm))
    }

    // Obtener últimos 3 días de RHR
    suspend fun getLast3DaysAverage(
        startTime: Long,
        endTime: Long
    ): Double = withContext(Dispatchers.IO) {
        val list = dao.getLastNDays(startTime, endTime, 3)
        if (list.isEmpty()) 0.0 else list.average()
    }
}
