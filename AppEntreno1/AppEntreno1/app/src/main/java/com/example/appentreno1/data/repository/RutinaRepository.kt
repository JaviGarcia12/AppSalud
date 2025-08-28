package com.example.appentreno1.data.repository

import com.example.appentreno1.data.local.dao.DiaDao
import com.example.appentreno1.data.local.dao.RutinaDao
import com.example.appentreno1.data.local.entity.DiaEntity
import com.example.appentreno1.data.local.entity.RutinaEntity
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class RutinaRepository @Inject constructor(
    private val rutinaDao: RutinaDao,
    private val diaDao: DiaDao
) {
    /** Trae todas las rutinas en un Flow<List<RutinaEntity>> */
    fun getAllRutinas(): Flow<List<RutinaEntity>> =
        rutinaDao.getAllRutinas()

    /** Inserta una rutina y devuelve su nuevo ID */
    suspend fun insertRutina(rutina: RutinaEntity): Long =
        rutinaDao.insertRutina(rutina)

    /** Borra una rutina */
    suspend fun deleteRutina(rutina: RutinaEntity) =
        rutinaDao.deleteRutina(rutina)

    /** ¿Está vacío el listado de rutinas? */
    suspend fun isRutinasEmpty(): Boolean {
        return rutinaDao.countRutinas() == 0
    }

    /** Inserta un día en la base de datos */
    suspend fun insertDia(dia: DiaEntity): Long =
        diaDao.insertDia(dia)

}
