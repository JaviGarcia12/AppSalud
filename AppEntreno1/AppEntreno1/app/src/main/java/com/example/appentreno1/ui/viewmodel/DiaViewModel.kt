// app/src/main/java/com/example/appentreno1/ui/viewmodel/DiaViewModel.kt
package com.example.appentreno1.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.example.appentreno1.data.local.entity.DiaEntity
import com.example.appentreno1.data.repository.DiaRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class DiaViewModel @Inject constructor(
    private val repository: DiaRepository
) : ViewModel() {

    /**
     * Convierte el Flow<List<DiaEntity>> en LiveData<List<DiaEntity>>
     * para que el fragment pueda usar .observe(...)
     */
    fun diasDeRutina(rutinaId: Long): LiveData<List<DiaEntity>> {
        return repository.getDiasPorRutina(rutinaId).asLiveData()
    }

    fun insertDia(dia: DiaEntity) {
        viewModelScope.launch {
            repository.insertDia(dia)
        }
    }

    fun deleteDia(dia: DiaEntity) {
        viewModelScope.launch {
            repository.deleteDia(dia)
        }
    }
}
