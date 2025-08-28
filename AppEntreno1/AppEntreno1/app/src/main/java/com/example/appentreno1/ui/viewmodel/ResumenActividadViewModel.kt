package com.example.appentreno1.ui.viewmodel

import androidx.lifecycle.*
import com.example.appentreno1.data.local.dao.ActivitySampleDao
import com.example.appentreno1.data.local.entity.ActivitySampleEntity
import com.example.appentreno1.data.local.entity.ActividadFisicaEntity
import com.example.appentreno1.data.local.entity.SuenoEntity
import com.example.appentreno1.data.repository.ResumenActividadRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import java.util.*
import javax.inject.Inject

@HiltViewModel
class ResumenActividadViewModel @Inject constructor(
    private val repo: ResumenActividadRepository
) : ViewModel() {

    private val _activityCounts = MutableLiveData<List<ActivitySampleDao.ActivityCount>>(emptyList())
    val activityCounts: LiveData<List<ActivitySampleDao.ActivityCount>> = _activityCounts

    private val _actividadesSemana = MutableLiveData<List<ActividadFisicaEntity>>(emptyList())
    val actividadesSemana: LiveData<List<ActividadFisicaEntity>> = _actividadesSemana

    private val _sueno = MutableLiveData(0)
    val sueno: LiveData<Int> = _sueno

    /** Carga pasos, tipos de actividad y sueño */
    fun cargarDatosSemana() {
        viewModelScope.launch {
            val now = Calendar.getInstance()
            val end = now.timeInMillis
            val start = Calendar.getInstance().apply {
                timeInMillis = end
                add(Calendar.DAY_OF_YEAR, -7)
            }.timeInMillis

            _activityCounts.postValue(repo.getActivityCountsBetween(start, end))
            _actividadesSemana.postValue(repo.getActividadesEntre(start, end))
            cargarSuenoDelDia()
        }
    }

    /** Cargar sueño de hoy */
    fun cargarSuenoDelDia() {
        viewModelScope.launch {
            val today = Calendar.getInstance().apply {
                // si quieres normalizar al inicio de día, hazlo aquí
            }.timeInMillis
            _sueno.postValue(repo.getSuenoHoy(today) ?: 0)
        }
    }

    /** Guardar sueño */
    fun guardarSueno(valor: Int) {
        viewModelScope.launch {
            val hoy = Calendar.getInstance().timeInMillis
            repo.saveSuenoHoy(SuenoEntity(date = hoy, valor = valor))
            _sueno.postValue(valor)
        }
    }
}
