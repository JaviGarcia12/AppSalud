// app/src/main/java/com/example/appentreno1/ui/viewmodel/UsuarioViewModel.kt
package com.example.appentreno1.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.appentreno1.data.local.dao.UsuarioDao
import com.example.appentreno1.data.local.entity.UsuarioEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class UsuarioViewModel @Inject constructor(
    private val usuarioDao: UsuarioDao
) : ViewModel() {

    val usuarioActual: LiveData<UsuarioEntity?> = usuarioDao.getUsuario()

    fun guardarUsuario(usuario: UsuarioEntity) {
        viewModelScope.launch {
            usuarioDao.insertOrUpdate(usuario)
        }
    }
}
