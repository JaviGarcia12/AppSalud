package com.example.appentreno1.data.repository

import com.example.appentreno1.data.local.dao.DiaDao
import com.example.appentreno1.data.local.entity.DiaEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class DiaRepository @Inject constructor(
    private val diaDao: DiaDao
) {

    /** Devuelve todos los días que pertenezcan a una rutina concreta. */
    fun getDiasPorRutina(rutinaId: Long): Flow<List<DiaEntity>> =
        diaDao.getDiasPorRutina(rutinaId)

    /** Inserta un día y retorna su ID. */
    suspend fun insertDia(dia: DiaEntity): Long =
        diaDao.insertDia(dia)

    /** Borra el día indicado. */
    suspend fun deleteDia(dia: DiaEntity) =
        diaDao.deleteDia(dia)
}
