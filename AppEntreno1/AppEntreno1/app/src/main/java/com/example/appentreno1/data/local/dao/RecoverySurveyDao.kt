// app/src/main/java/com/example/appentreno1/data/local/dao/RecoverySurveyDao.kt
package com.example.appentreno1.data.local.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import com.example.appentreno1.data.local.entity.RecoverySurveyEntity

@Dao
interface RecoverySurveyDao {

    /**
     * Devuelve los últimos N niveles de recuperación (campo nivelRecuperacion)
     * entre dos timestamps. Ordena por 'timestamp' descendente y limita a 'limit'.
     */
    @Query("""
        SELECT nivelRecuperacion
        FROM recovery_survey_table
        WHERE timestamp BETWEEN :start AND :end
        ORDER BY timestamp DESC
        LIMIT :limit
    """)
    suspend fun getLastNDays(
        start: Long,
        end: Long,
        limit: Int
    ): List<Int>

    @Insert
    suspend fun insertSurvey(survey: RecoverySurveyEntity): Long

    /**
     * Obtiene todas las encuestas guardadas (ordenadas por timestamp descendente).
     */
    @Query("SELECT * FROM recovery_survey_table ORDER BY timestamp DESC")
    suspend fun getAllSurveys(): List<RecoverySurveyEntity>
}
