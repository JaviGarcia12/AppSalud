package com.example.appentreno1.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.launch

/**
 * Maneja el login y la validación del PIN
 */
class AuthViewModel : ViewModel() {

    // Ejemplo: estado de autenticación
    val isLoggedIn = MutableStateFlow(false)
    val pinCorrecto = MutableStateFlow(false)

    fun loginConCredenciales(usuario: String, password: String) {
        // Aquí iría la lógica real de login (p. ej., verificar en servidor o en Prefs)
        viewModelScope.launch {
            // Supongamos validamos y establecemos isLoggedIn = true
            isLoggedIn.value = true
        }
    }

    fun validarPin(pinIngresado: String, pinGuardado: String) {
        viewModelScope.launch {
            pinCorrecto.value = pinIngresado == pinGuardado
        }
    }
}
