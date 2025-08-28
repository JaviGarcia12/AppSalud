package com.example.appentreno1.ui.viewmodel

import android.content.SharedPreferences
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.launch

/**
 * Gestiona los datos del usuario (sexo, edad, objetivo, nivel de actividad).
 * Podrías guardarlos en SharedPreferences a través de PrefsManager.
 */
class PerfilViewModel(
    private val prefs: SharedPreferences
) : ViewModel() {

    fun guardarPerfil(
        sexo: String,
        edad: Int,
        objetivo: String,
        nivelActividad: String
    ) {
        viewModelScope.launch {
            prefs.edit().apply {
                putString("sexo", sexo)
                putInt("edad", edad)
                putString("objetivo", objetivo)
                putString("nivelActividad", nivelActividad)
                apply()
            }
        }
    }

    fun obtenerSexo(): String? = prefs.getString("sexo", null)
    fun obtenerEdad(): Int = prefs.getInt("edad", 0)
    fun obtenerObjetivo(): String? = prefs.getString("objetivo", null)
    fun obtenerNivelActividad(): String? = prefs.getString("nivelActividad", null)
}
