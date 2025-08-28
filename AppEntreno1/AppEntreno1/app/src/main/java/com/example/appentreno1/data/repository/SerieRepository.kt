// app/src/main/java/com/example/appentreno1/data/repository/SerieRepository.kt
package com.example.appentreno1.data.repository

import com.example.appentreno1.data.local.dao.SerieDao
import com.example.appentreno1.data.local.entity.SerieEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SerieRepository @Inject constructor(
    private val serieDao: SerieDao
) {
    /** Devuelve todas las series de un ejercicio dado */
    fun getSeriesPorEjercicio(ejercicioId: Long): Flow<List<SerieEntity>> =
        serieDao.getSeriesPorEjercicio(ejercicioId)

    /** Inserta una serie y devuelve su nuevo ID */
    suspend fun insertSerie(serie: SerieEntity): Long =
        serieDao.insertSerie(serie)

    /** Actualiza una serie existente */
    suspend fun updateSerie(serie: SerieEntity) =
        serieDao.updateSerie(serie)

    /** Elimina una serie */
    suspend fun deleteSerie(serie: SerieEntity) =
        serieDao.deleteSerie(serie)
}
