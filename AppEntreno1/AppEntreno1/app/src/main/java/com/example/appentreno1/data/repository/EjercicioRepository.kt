// app/src/main/java/com/example/appentreno1/data/repository/EjercicioRepository.kt
package com.example.appentreno1.data.repository

import androidx.lifecycle.LiveData
import com.example.appentreno1.data.local.dao.EjercicioDao
import com.example.appentreno1.data.local.entity.EjercicioEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class EjercicioRepository @Inject constructor(
    private val ejercicioDao: EjercicioDao
) {

    /** 1) Ahora devolvemos Flow<List<EjercicioEntity>> */
    fun getEjerciciosPorDia(diaId: Long): Flow<List<EjercicioEntity>> =
        ejercicioDao.getEjerciciosPorDia(diaId)

    /** 2) Devolver cuántos días con ejercicio en un rango */
    suspend fun countDiasConEjercicioEntre(start: Long, end: Long): Int = withContext(Dispatchers.IO) {
        ejercicioDao.countDiasConEjercicioEntre(start, end)
    }

    fun getAllEjercicios(): Flow<List<EjercicioEntity>> =
        ejercicioDao.getAllEjercicios()

    /** 3) Insertar un ejercicio, devuelve el ID generado */
    suspend fun insertEjercicio(ejercicio: EjercicioEntity): Long = withContext(Dispatchers.IO) {
        ejercicioDao.insertEjercicio(ejercicio)
    }

    /** 4) Borrar un ejercicio */
    suspend fun deleteEjercicio(ejercicio: EjercicioEntity) = withContext(Dispatchers.IO) {
        ejercicioDao.deleteEjercicio(ejercicio)
    }


}
