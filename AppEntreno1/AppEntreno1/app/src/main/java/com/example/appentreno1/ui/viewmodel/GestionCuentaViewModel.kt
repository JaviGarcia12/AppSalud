// app/src/main/java/com/example/appentreno1/ui/viewmodel/GestionCuentaViewModel.kt
package com.example.appentreno1.ui.viewmodel

import androidx.lifecycle.*
import com.example.appentreno1.data.local.entity.UsuarioEntity
import com.example.appentreno1.data.repository.UsuarioRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class GestionCuentaViewModel @Inject constructor(
    private val usuarioRepo: UsuarioRepository
) : ViewModel() {

    // Exponemos el LiveData<UsuarioEntity?> desde el DAO
    val usuarioLive: LiveData<UsuarioEntity?> = usuarioRepo.getUsuarioLiveData()

    // Para mensajes de feedback
    private val _mensaje = MutableLiveData<String?>()
    val mensaje: LiveData<String?> = _mensaje

    // Guardar o actualizar en Room
    fun guardarUsuario(usuario: UsuarioEntity) {
        viewModelScope.launch {
            usuarioRepo.insertOrUpdate(usuario)
            _mensaje.value = "Perfil guardado correctamente"
        }
    }

    fun limpiarMensaje() {
        _mensaje.value = null
    }
}
