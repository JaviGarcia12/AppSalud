// app/src/main/java/com/example/appentreno1/ui/viewmodel/SerieViewModel.kt
package com.example.appentreno1.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.viewModelScope
import com.example.appentreno1.data.local.entity.SerieEntity
import com.example.appentreno1.data.repository.SerieRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class  SerieViewModel @Inject constructor(
    private val repository: SerieRepository
) : ViewModel() {

    /**
     * Devuelve un LiveData<List<SerieEntity>> para que el fragment observe.
     */
    fun seriesDeEjercicio(ejercicioId: Long): LiveData<List<SerieEntity>> {
        return repository.getSeriesPorEjercicio(ejercicioId).asLiveData()
    }

    /**
     * Inserta una Serie (uso de viewModelScope para lanzar el coroutine).
     */
    fun insertSerie(serie: SerieEntity) {
        viewModelScope.launch {
            repository.insertSerie(serie)
        }
    }

    /**
     * Elimina una Serie.
     */
    fun deleteSerie(serie: SerieEntity) {
        viewModelScope.launch {
            repository.deleteSerie(serie)
        }
    }
}
