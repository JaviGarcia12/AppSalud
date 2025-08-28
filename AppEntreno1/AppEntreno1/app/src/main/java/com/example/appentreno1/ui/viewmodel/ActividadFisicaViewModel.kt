package com.example.appentreno1.ui.viewmodel

import androidx.lifecycle.*
import com.example.appentreno1.data.local.entity.ActividadFisicaEntity
import com.example.appentreno1.data.repository.ActividadFisicaRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ActividadFisicaViewModel @Inject constructor(
    private val repo: ActividadFisicaRepository
) : ViewModel() {

    private val _sesionesHoy = MutableLiveData<List<ActividadFisicaEntity>>()
    val sesionesHoy: LiveData<List<ActividadFisicaEntity>> = _sesionesHoy

    /** Inserta y refresca lista de hoy */
    fun insertarYRefrescarHoy(activity: ActividadFisicaEntity) = viewModelScope.launch {
        repo.insertActividad(activity)
        _sesionesHoy.postValue(repo.getActividadesHoy())
    }

    /** Borra y refresca lista de hoy */
    fun borrarYRefrescarHoy(activity: ActividadFisicaEntity) = viewModelScope.launch {
        repo.deleteActividad(activity)
        _sesionesHoy.postValue(repo.getActividadesHoy())
    }

    /** Carga sesiones de hoy inicialmente */
    fun cargarSesionesHoy() = viewModelScope.launch {
        _sesionesHoy.postValue(repo.getActividadesHoy())
    }
}
