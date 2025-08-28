package com.example.appentreno1.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel para manejar el estado de autenticación (login + PIN).
 */
class AuthViewModel : ViewModel() {

    // Flow que indica si el usuario está “logueado” (credenciales correctas)
    val isLoggedIn = MutableStateFlow(false)

    // Flow que indica si el PIN ingresado es correcto
    val pinCorrecto = MutableStateFlow(false)

    fun loginConCredenciales(usuario: String, password: String) {
        viewModelScope.launch {
            // Aquí podrías llamar a un repositorio real.
            // En este ejemplo, si usuario y contraseña no están vacíos → logueado
            isLoggedIn.value = (usuario.isNotEmpty() && password.isNotEmpty())
        }
    }

    fun validarPin(pinIngresado: String, pinGuardado: String) {
        viewModelScope.launch {
            pinCorrecto.value = (pinIngresado == pinGuardado)
        }
    }
}
