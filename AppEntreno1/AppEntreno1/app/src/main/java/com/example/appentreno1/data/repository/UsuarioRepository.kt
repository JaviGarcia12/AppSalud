// app/src/main/java/com/example/appentreno1/data/repository/UsuarioRepository.kt
package com.example.appentreno1.data.repository

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import com.example.appentreno1.data.local.dao.UsuarioDao
import com.example.appentreno1.data.local.entity.UsuarioEntity
import com.example.appentreno1.data.model.Usuario
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class UsuarioRepository @Inject constructor(
    private val usuarioDao: UsuarioDao
) {
    //
    // 1) LiveData “hardcodeado” con datos de ejemplo (Para cálculo nutricional inmediato)
    //
    private val _usuarioLive = MutableLiveData<Usuario>(
        Usuario(
            pesoKg = 70.0,
            alturaCm = 175.0,
            edadAnos = 25,
            sexo = "H",
            factorActividad = 1.55,
            objetivoCalorico = "mantener"
        )
    )
    val usuarioLive: LiveData<Usuario> = _usuarioLive

    //
    // 2) Room LiveData para UsuarioEntity (persistencia real)
    //
    fun getUsuarioLiveData(): LiveData<UsuarioEntity?> = usuarioDao.getUsuario()

    suspend fun insertOrUpdate(usuario: UsuarioEntity) = withContext(Dispatchers.IO) {
        usuarioDao.insertOrUpdate(usuario)
    }

    /**
     * Si quieres que “usuarioLive” (hardcodeado) se actualice cuando cambie la BD,
     * podrías observar el LiveData<UsuarioEntity?> y mapearlo a Usuario. Pero para
     * simplificar, aquí dejamos esos dos canales separados:
     *   • usuarioLive (model.Usuario) → para nutrición instantánea (sin persistencia).
     *   • getUsuarioLiveData() → para gestión de cuenta (la persistencia real).
     */
    fun actualizarUsuario(hardcodeado: Usuario) {
        _usuarioLive.value = hardcodeado
    }
}
