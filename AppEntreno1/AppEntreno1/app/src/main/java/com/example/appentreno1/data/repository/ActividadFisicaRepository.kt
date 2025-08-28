package com.example.appentreno1.data.repository

import com.example.appentreno1.data.local.dao.ActividadFisicaDao
import com.example.appentreno1.data.local.entity.ActividadFisicaEntity
import javax.inject.Inject
import java.util.*

class ActividadFisicaRepository @Inject constructor(
    private val dao: ActividadFisicaDao
) {
    suspend fun insertActividad(activity: ActividadFisicaEntity): Long =
        dao.insertActividad(activity)

    suspend fun deleteActividad(activity: ActividadFisicaEntity) {
        dao.deleteActividad(activity)
    }

    suspend fun getActividadesEntre(start: Long, end: Long): List<ActividadFisicaEntity> =
        dao.getActividadesEntre(start, end)

    /** Calcula los límites de hoy y pide al DAO */
    suspend fun getActividadesHoy(): List<ActividadFisicaEntity> {
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, 0); cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0); cal.set(Calendar.MILLISECOND, 0)
        val start = cal.timeInMillis
        val end   = start + 24 * 60 * 60 * 1000 - 1
        return dao.getActividadesHoy(start, end)
    }
}
