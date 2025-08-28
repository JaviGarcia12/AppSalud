// app/src/main/java/com/example/appentreno1/ui/viewmodel/ComidasViewModel.kt
package com.example.appentreno1.ui.viewmodel

import androidx.lifecycle.*
import com.example.appentreno1.data.repository.ComidaRepository
import com.example.appentreno1.data.local.entity.ComidaEntity
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.collect
import javax.inject.Inject

@HiltViewModel
class ComidasViewModel @Inject constructor(
    private val comidaRepo: ComidaRepository
) : ViewModel() {

    private val _todasComidas = MutableLiveData<List<ComidaEntity>>()
    val todasComidas: LiveData<List<ComidaEntity>> get() = _todasComidas

    init {
        loadComidas()
    }

    private fun loadComidas() {
        viewModelScope.launch {
            comidaRepo.getAllComidas().collect {
                _todasComidas.value = it
            }
        }
    }

    fun deleteComidaLocal(comida: ComidaEntity) {
        viewModelScope.launch {
            comidaRepo.deleteComidaLocal(comida)
        }
    }
}
