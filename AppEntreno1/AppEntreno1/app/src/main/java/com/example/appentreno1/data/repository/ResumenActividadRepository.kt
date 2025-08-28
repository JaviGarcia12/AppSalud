package com.example.appentreno1.data.repository

import com.example.appentreno1.data.local.dao.ActivitySampleDao
import com.example.appentreno1.data.local.dao.ActividadFisicaDao
import com.example.appentreno1.data.local.dao.SuenoDao
import com.example.appentreno1.data.local.entity.SuenoEntity
import javax.inject.Inject

class ResumenActividadRepository @Inject constructor(
    private val sampleDao: ActivitySampleDao,
    private val actividadFisicaDao: ActividadFisicaDao,
    private val suenoDao: SuenoDao
) {
    /** Para el PieChart: cuántas muestras de cada tipo */
    suspend fun getActivityCountsBetween(start: Long, end: Long) =
        sampleDao.getCountsBetween(start, end)

    /** Para el BarChart: lista de actividades físicas con pasos */
    suspend fun getActividadesEntre(start: Long, end: Long) =
        actividadFisicaDao.getActividadesEntre(start, end)

    /** Sueño de hoy */
    suspend fun getSuenoHoy(date: Long): Int? =
        suenoDao.getSuenoForDate(date)?.valor

    /** Guardar/actualizar sueño */
    suspend fun saveSuenoHoy(sueno: SuenoEntity) =
        suenoDao.insertOrUpdate(sueno)
}
