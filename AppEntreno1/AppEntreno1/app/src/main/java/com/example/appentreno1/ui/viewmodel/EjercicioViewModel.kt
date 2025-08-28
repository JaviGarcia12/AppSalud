// app/src/main/java/com/example/appentreno1/ui/viewmodel/EjercicioViewModel.kt
package com.example.appentreno1.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.example.appentreno1.data.local.entity.EjercicioEntity
import com.example.appentreno1.data.repository.EjercicioRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

/**
 * ViewModel para EjerciciosFragment.
 * Toma "diaId" directamente de SavedStateHandle, que SafeArgs le inyecta automáticamente.
 */
@HiltViewModel
class EjercicioViewModel @Inject constructor(
    private val repository: EjercicioRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    // Extraemos diaId (Long) que se pasó como argumento al fragmento
    private val diaId: Long = checkNotNull(savedStateHandle["diaId"])

    /** LiveData que expone los ejercicios de este día */
    val ejercicios: LiveData<List<EjercicioEntity>> =
        repository.getEjerciciosPorDia(diaId).asLiveData()

    /** Inserta un nuevo ejercicio dado su nombre y el diaId interno */
    fun insertEjercicio(ejercicio: EjercicioEntity) {
        viewModelScope.launch {
            repository.insertEjercicio(ejercicio)
        }
    }

    val ejerciciosLive: LiveData<List<EjercicioEntity>> =
        repository.getAllEjercicios().asLiveData()

    fun agregarEjercicio(nombre: String, diaId: Long) = viewModelScope.launch {
        repository.insertEjercicio(EjercicioEntity(nombre = nombre, diaId = diaId))
    }


    /** Elimina un ejercicio existente */
    fun deleteEjercicio(ejercicio: EjercicioEntity) = viewModelScope.launch {
        repository.deleteEjercicio(ejercicio)
    }

    fun ejerciciosPorDia(diaId: Long): LiveData<List<EjercicioEntity>> {
        return repository.getEjerciciosPorDia(diaId).asLiveData()
    }
}
