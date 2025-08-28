// app/src/main/java/com/example/appentreno1/ui/viewmodel/EntrenoViewModel.kt
package com.example.appentreno1.ui.viewmodel

import androidx.lifecycle.*
import com.example.appentreno1.data.repository.EntrenoRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class EntrenoViewModel @Inject constructor(
    private val entrRepo: EntrenoRepository
) : ViewModel() {

    private val _recomendaciones = MutableLiveData<Map<Long, String>>(emptyMap())
    val recomendaciones: LiveData<Map<Long, String>> = _recomendaciones

    private val _evolution1RM = MutableLiveData<List<Pair<Int, Double>>>()
    val evolution1RM: LiveData<List<Pair<Int, Double>>> = _evolution1RM

    /** Carga recomendaciones según objetivo para cada ejercicioId. */
    fun loadRecomendaciones(ejercicioIds: List<Long>, objetivo: String) {
        viewModelScope.launch {
            val mapa = mutableMapOf<Long, String>()
            ejercicioIds.forEach { id ->
                val texto = when (objetivo.lowercase()) {
                    "hipertrofia"  -> entrRepo.getHipertrofiaRecomendation(id)
                    "fuerza"       -> entrRepo.getFuerzaRecomendation(id)
                    "resistencia"  -> entrRepo.getResistenciaRecomendation(id)
                    else           -> "Objetivo desconocido"
                }
                mapa[id] = texto
            }
            _recomendaciones.postValue(mapa)
        }
    }

    /** Carga evolución de 1RM para un ejercicio dado. */
    fun load1RMEvolution(ejercicioId: Long) {
        viewModelScope.launch {
            val lista = entrRepo.get1RMEvolution(ejercicioId)
            _evolution1RM.postValue(lista)
        }
    }
}
