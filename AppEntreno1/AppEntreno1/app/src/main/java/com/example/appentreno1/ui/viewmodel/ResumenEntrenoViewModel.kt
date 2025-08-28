// app/src/main/java/com/example/appentreno1/ui/viewmodel/ResumenEntrenoViewModel.kt
package com.example.appentreno1.ui.viewmodel

import androidx.lifecycle.*
import com.example.appentreno1.data.local.entity.ActividadFisicaEntity
import com.example.appentreno1.data.repository.ActividadFisicaRepository
import com.example.appentreno1.data.repository.ComidaRepository
import com.example.appentreno1.data.repository.EjercicioRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import java.util.*
import javax.inject.Inject

/**
 * ViewModel que calcula los indicadores semanales:
 *  - Días entrenados esta semana
 *  - % Cumplido Entreno en función de un objetivo de días
 *  - Días con comida esta semana
 *  - % Cumplido Comidas en función de un objetivo de días
 *  - Pasos totales de la semana
 *  - Pasos por cada día de la semana (para el gráfico)
 */
@HiltViewModel
class ResumenEntrenoViewModel @Inject constructor(
    private val ejercicioRepo: EjercicioRepository,
    private val comidaRepo: ComidaRepository,
    private val actividadRepo: ActividadFisicaRepository
) : ViewModel() {

    // 1) Rango de la semana actual (lunes 00:00 a domingo 23:59:59.999)
    private var inicioSemanaTs: Long = 0L
    private var finSemanaTs: Long = 0L

    // —————————————————————————————————————————————
    // Días entrenados (COUNT DISTINCT diaId entre lunes y domingo)
    // —————————————————————————————————————————————
    private val _diasEntrenados = MutableLiveData<Int>(0)
    val diasEntrenados: LiveData<Int> = _diasEntrenados

    fun cargarDiasEntrenados() {
        viewModelScope.launch {
            val count: Int =
                ejercicioRepo.countDiasConEjercicioEntre(inicioSemanaTs, finSemanaTs)
            _diasEntrenados.value = count
        }
    }

    // —————————————————————————————————————————————
    // Días con comida (COUNT DISTINCT día en comida_entity)
    // —————————————————————————————————————————————
    private val _diasConComida = MutableLiveData<Int>(0)
    val diasConComida: LiveData<Int> = _diasConComida

    fun cargarDiasConComida() {
        viewModelScope.launch {
            val count: Int =
                comidaRepo.countDiasConComidaEntre(inicioSemanaTs, finSemanaTs)
            _diasConComida.value = count
        }
    }

    // —————————————————————————————————————————————
    // Pasos totales de la semana (suma de “pasos”)
    // —————————————————————————————————————————————
    private val _pasosTotales = MutableLiveData<Int>(0)
    val pasosTotales: LiveData<Int> = _pasosTotales

    fun cargarPasosTotales() {
        viewModelScope.launch {
            val listaActividades: List<ActividadFisicaEntity> =
                actividadRepo.getActividadesEntre(inicioSemanaTs, finSemanaTs)
            val suma = listaActividades.sumOf { it.pasos }
            _pasosTotales.value = suma
        }
    }

    // —————————————————————————————————————————————
    // Pasos por día de la semana (lunes → domingo)
    // —————————————————————————————————————————————
    private val _pasosPorDia = MutableLiveData<List<Int>>(emptyList())
    val pasosPorDia: LiveData<List<Int>> = _pasosPorDia

    fun cargarPasosPorDiaSemana() {
        viewModelScope.launch {
            // Obtenemos TODAS las actividades entre inicioSemanaTs y finSemanaTs
            val listaActividades: List<ActividadFisicaEntity> =
                actividadRepo.getActividadesEntre(inicioSemanaTs, finSemanaTs)

            // Creamos un calendario a partir de inicioSemanaTs (lunes)
            val cal = Calendar.getInstance()
            cal.timeInMillis = inicioSemanaTs

            val sumaDiaria = mutableListOf<Int>()
            // Para cada uno de los 7 días (lunes = índice 0, martes = índice 1, ... domingo = 6)
            for (i in 0..6) {
                val diaInicio = cal.timeInMillis

                // Ajustamos a las 23:59:59.999 de ese mismo día
                cal.set(Calendar.HOUR_OF_DAY, 23)
                cal.set(Calendar.MINUTE, 59)
                cal.set(Calendar.SECOND, 59)
                cal.set(Calendar.MILLISECOND, 999)
                val diaFin = cal.timeInMillis

                // Filtramos las actividades que caen en ese rango
                val sumaDia = listaActividades
                    .filter { it.fecha in diaInicio..diaFin }
                    .sumOf { it.pasos }

                sumaDiaria.add(sumaDia)

                // Pasamos al siguiente día a las 00:00
                cal.set(Calendar.HOUR_OF_DAY, 0)
                cal.set(Calendar.MINUTE, 0)
                cal.set(Calendar.SECOND, 0)
                cal.set(Calendar.MILLISECOND, 0)
                cal.add(Calendar.DATE, 1)
            }
            _pasosPorDia.postValue(sumaDiaria)
        }
    }

    // —————————————————————————————————————————————
    // Porcentaje de cumplimiento del entrenamiento
    // —————————————————————————————————————————————
    private val _porcentajeEntreno = MediatorLiveData<Int>()
    val porcentajeEntreno: LiveData<Int> = _porcentajeEntreno

    // —————————————————————————————————————————————
    // Porcentaje de cumplimiento de comidas
    // —————————————————————————————————————————————
    private val _porcentajeComida = MediatorLiveData<Int>()
    val porcentajeComida: LiveData<Int> = _porcentajeComida

    // Objetivos semanales (p. ej. entrenar 4 días, comidas 7 días)
    private val objetivoDiasEntreno = 4
    private val objetivoDiasComida = 7

    init {
        // 1) Calcular rango de la semana (lunes 00:00 → domingo 23:59:59)
        val (inicio, fin) = calcularRangoSemanaActual()
        inicioSemanaTs = inicio
        finSemanaTs = fin

        // 2) Conectar MediatorLiveData
        _porcentajeEntreno.addSource(_diasEntrenados) { recalcPorcentajeEntreno() }
        _porcentajeEntreno.addSource(_diasConComida)   { recalcPorcentajeEntreno() }

        _porcentajeComida.addSource(_diasConComida)   { recalcPorcentajeComida() }
        _porcentajeComida.addSource(_diasEntrenados) { recalcPorcentajeComida() }

        // 3) Carga inicial de los datos
        cargarTodosLosDatos()
    }

    private fun cargarTodosLosDatos() {
        cargarDiasEntrenados()
        cargarDiasConComida()
        cargarPasosTotales()
        cargarPasosPorDiaSemana()
    }

    private fun recalcPorcentajeEntreno() {
        val dias = _diasEntrenados.value ?: 0
        val pct = if (objetivoDiasEntreno > 0) {
            ((dias.toFloat() / objetivoDiasEntreno.toFloat()) * 100).toInt()
                .coerceAtMost(100)
        } else 0
        _porcentajeEntreno.value = pct
    }

    private fun recalcPorcentajeComida() {
        val dias = _diasConComida.value ?: 0
        val pct = if (objetivoDiasComida > 0) {
            ((dias.toFloat() / objetivoDiasComida.toFloat()) * 100).toInt()
                .coerceAtMost(100)
        } else 0
        _porcentajeComida.value = pct
    }

    /**
     * Devuelve un Pair(inicioSemanaTs, finSemanaTs) para la semana actual:
     *  lunes 00:00 → domingo 23:59:59.999.
     */
    private fun calcularRangoSemanaActual(): Pair<Long, Long> {
        val cal = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        // Ajustar al lunes de esta semana
        while (cal.get(Calendar.DAY_OF_WEEK) != Calendar.MONDAY) {
            cal.add(Calendar.DATE, -1)
        }
        val inicio = cal.timeInMillis

        // Avanzar hasta domingo 23:59:59.999
        cal.add(Calendar.DATE, 6)
        cal.set(Calendar.HOUR_OF_DAY, 23)
        cal.set(Calendar.MINUTE, 59)
        cal.set(Calendar.SECOND, 59)
        cal.set(Calendar.MILLISECOND, 999)
        val fin = cal.timeInMillis

        return inicio to fin
    }
}
