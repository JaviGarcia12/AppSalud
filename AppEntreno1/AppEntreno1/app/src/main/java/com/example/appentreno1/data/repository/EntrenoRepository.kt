// app/src/main/java/com/example/appentreno1/data/repository/EntrenoRepository.kt
package com.example.appentreno1.data.repository

import com.example.appentreno1.data.local.dao.SerieDao
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class EntrenoRepository @Inject constructor(
    private val serieDao: SerieDao
) {

    /** Chequeo de estancamiento basándome en las últimas 4 series (2 vs 2). */
    private suspend fun isExerciseStuckByLastSeries(ejercicioId: Long): Boolean = withContext(Dispatchers.IO) {
        val all = serieDao.getAllSeriesForExercise(ejercicioId)
        if (all.size < 4) return@withContext false
        val ultimas2 = all.takeLast(2).map { it.peso }
        val prev2 = all.takeLast(4).take(2).map { it.peso }
        val maxUltimas = ultimas2.maxOrNull() ?: 0f
        val maxPrev = prev2.maxOrNull() ?: 0f
        return@withContext (maxUltimas <= maxPrev)
    }

    /** Chequeo de estancamiento en repeticiones (últimas 4 series). */
    private suspend fun isRepsStuckByLastSeries(ejercicioId: Long): Boolean = withContext(Dispatchers.IO) {
        val all = serieDao.getAllSeriesForExercise(ejercicioId)
        if (all.size < 4) return@withContext false
        val ult2 = all.takeLast(2).map { it.repeticiones }
        val prev2 = all.takeLast(4).take(2).map { it.repeticiones }
        val maxUlt2 = ult2.maxOrNull() ?: 0
        val maxPrev2 = prev2.maxOrNull() ?: 0
        return@withContext (maxUlt2 <= maxPrev2)
    }

    /** Recomendación para hipertrofia basándose en estancamiento de peso/reps. */
    suspend fun getHipertrofiaRecomendation(ejercicioId: Long): String = withContext(Dispatchers.IO) {
        val pesoStuck = isExerciseStuckByLastSeries(ejercicioId)
        val repsStuck = isRepsStuckByLastSeries(ejercicioId)

        return@withContext when {
            pesoStuck ->
                "Has usado el mismo peso en tus últimas 2 series. Para hipertrofia, añade 2.5 kg o +1–2 repeticiones."
            repsStuck ->
                "No has aumentado repeticiones en tus últimas 2 series. Mantén peso e intenta +1–2 rep en la próxima serie."
            else ->
                "Sigues progresando: continúa con tu plan actual."
        }
    }

    suspend fun getFuerzaRecomendation(ejercicioId: Long): String = withContext(Dispatchers.IO) {
        val pesoStuck = isExerciseStuckByLastSeries(ejercicioId)
        return@withContext if (pesoStuck)
            "No subes peso desde hace 2 series. Para fuerza, mantén carga y baja reps a 5–7 por serie."
        else
            "Sigue con la progresión de fuerza habitual."
    }

    suspend fun getResistenciaRecomendation(ejercicioId: Long): String = withContext(Dispatchers.IO) {
        val repsStuck = isRepsStuckByLastSeries(ejercicioId)
        return@withContext if (repsStuck)
            "No aumentas reps en las últimas 2 series. Para resistencia, reduce 10–15 s de descanso o añade +5–10 rep."
        else
            "Excelente progreso en reps. Sigue así."
    }

    /** Retorna pares (índiceSerie, 1RM) para graficar la evolución. */
    suspend fun get1RMEvolution(ejercicioId: Long): List<Pair<Int, Double>> = withContext(Dispatchers.IO) {
        val todas = serieDao.getAllSeriesForExercise(ejercicioId)
        todas.mapIndexed { idx, serie ->
            val oneRm = serie.peso * (1.0 + serie.repeticiones / 30.0)
            idx to oneRm
        }
    }
}
