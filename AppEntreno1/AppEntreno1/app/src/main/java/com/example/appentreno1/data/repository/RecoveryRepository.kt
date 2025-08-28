// app/src/main/java/com/example/appentreno1/data/repository/RecoveryRepository.kt

package com.example.appentreno1.data.repository

import com.example.appentreno1.data.local.dao.RecoverySurveyDao
import com.example.appentreno1.data.local.entity.RecoverySurveyEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Repositorio para manejar las encuestas de recuperación en la base de datos.
 */
@Singleton
class RecoveryRepository @Inject constructor(
    private val surveyDao: RecoverySurveyDao
) {

    /**
     * Inserta un nuevo nivel de recuperación.
     *
     * @param nivel El nivel de recuperación (por ejemplo, de 1 a 5).
     * @param timestamp El momento en milisegundos en que se registró la encuesta.
     * @return El ID generado en la base de datos (Long).
     */
    suspend fun insertRecoveryLevel(nivel: Int, timestamp: Long): Long =
        withContext(Dispatchers.IO) {
            // Creamos el objeto RecoverySurveyEntity con los campos correctos
            val survey = RecoverySurveyEntity(
                nivelRecuperacion = nivel,
                timestamp = timestamp
            )
            // Llamamos al DAO para insertarlo
            surveyDao.insertSurvey(survey)
        }

    /**
     * Obtiene los últimos N niveles de recuperación entre dos fechas dadas.
     *
     * @param start Marca de tiempo (inclusive) de inicio (en ms).
     * @param end Marca de tiempo (inclusive) de fin (en ms).
     * @param limit Cuántos resultados (máximo) queremos recuperar, ordenados por timestamp descendente.
     * @return Una lista de enteros con los niveles de recuperación.
     */
    suspend fun getLastNDaysLevels(start: Long, end: Long, limit: Int): List<Int> =
        withContext(Dispatchers.IO) {
            surveyDao.getLastNDays(start, end, limit)
        }

    /**
     * (Opcional) Si quieres obtener todas las encuestas ordenadas por fecha:
     */
    suspend fun getAllSurveys(): List<RecoverySurveyEntity> =
        withContext(Dispatchers.IO) {
            surveyDao.getAllSurveys()
        }
}
