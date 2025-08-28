// app/src/main/java/com/example/appentreno1/ui/viewmodel/RutinaViewModel.kt
package com.example.appentreno1.ui.viewmodel

import androidx.lifecycle.LiveData
import androidx.lifecycle.ViewModel
import androidx.lifecycle.asLiveData
import androidx.lifecycle.map
import androidx.lifecycle.viewModelScope
import com.example.appentreno1.data.local.dao.RutinaDao
import com.example.appentreno1.data.local.entity.DiaEntity
import com.example.appentreno1.data.local.entity.RutinaEntity
import com.example.appentreno1.data.repository.RutinaRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RutinaViewModel @Inject constructor(
    private val repository: RutinaRepository,
    private val dao: RutinaDao
) : ViewModel() {

    /** 1) LiveData con todas las rutinas */
    val rutinas: LiveData<List<RutinaEntity>> =
        repository.getAllRutinas().asLiveData()

    /** 2) Elimina una rutina */
    fun deleteRutina(rutina: RutinaEntity) = viewModelScope.launch {
        repository.deleteRutina(rutina)
    }

    /**
     * 3) Inserta rutina “Personalizada” (sin días extra).
     */
    fun insertarRutinaPersonalizada(nombre: String) = viewModelScope.launch {
        repository.insertRutina(
            RutinaEntity(
                nombre = nombre,
                esPlantilla = false
            )
        )
    }

    /**
     * 4) Inserta rutina “Predefinida” y crea días usando el ID real.
     */
    fun insertarRutinaPredefinida(nombre: String, dias: List<String>) = viewModelScope.launch {
        // a) Insertar la rutina; repository.insertRutina(...) retorna Long
        val nuevaRutinaId: Long = repository.insertRutina(
            RutinaEntity(
                nombre = nombre,
                esPlantilla = true
            )
        )
        // b) Ahora insertamos cada DíaEntity con rutinaId y timestamp
        dias.forEach { diaNombre ->
            val dia = DiaEntity(
                nombre = diaNombre,
                fechaTimestamp = System.currentTimeMillis(),
                rutinaId = nuevaRutinaId
            )
            repository.insertDia(dia)
        }
    }



}
