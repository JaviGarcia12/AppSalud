// app/src/main/java/com/example/appentreno1/data/local/dao/UsuarioDao.kt
package com.example.appentreno1.data.local.dao

import androidx.lifecycle.LiveData
import androidx.room.*
import com.example.appentreno1.data.local.entity.UsuarioEntity

@Dao
interface UsuarioDao {

    @Query("SELECT * FROM usuario_entity WHERE id = 1")
    fun getUsuario(): LiveData<UsuarioEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdate(usuario: UsuarioEntity)
}
