// app/src/main/java/com/example/appentreno1/ui/viewmodel/NutricionViewModel.kt
package com.example.appentreno1.ui.viewmodel

import androidx.lifecycle.*
import com.example.appentreno1.data.local.entity.ComidaEntity
import com.example.appentreno1.data.model.Usuario
import com.example.appentreno1.data.repository.ComidaRepository
import com.example.appentreno1.data.repository.UsuarioRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.math.roundToInt

@HiltViewModel
class NutricionViewModel @Inject constructor(
    private val comidaRepo: ComidaRepository,
    private val usuarioRepo: UsuarioRepository
) : ViewModel() {

    // 1) LiveData<Usuario> desde UsuarioRepository:
    val usuarioLive: LiveData<Usuario> = usuarioRepo.usuarioLive

    // 2) Obtener las comidas de hoy (Flow → LiveData)
    val comidasHoyLive: LiveData<List<ComidaEntity>> =
        comidaRepo.getComidasHoy(obtenerInicioDelDia(), obtenerFinDelDia()).asLiveData()

    // 3) Calorías objetivo (BMR → TDEE → ajuste “mantener”/“perder”/“ganar”)
    val objetivoCaloriasLive: LiveData<Int> = usuarioLive.map { calcularTargetCalories(it) }

    // 4) Proteína objetivo (2 g/kg; redondeado a Int)
    val objetivoProtLive: LiveData<Int> = usuarioLive.map { (it.pesoKg * 2.0).roundToInt() }

    // 5) Grasas objetivo (25 % calorías totales → g: kcal/9)
    val objetivoFatLive: LiveData<Int> = usuarioLive.map {
        val kcal = calcularTargetCalories(it)
        ((kcal * 0.25) / 9.0).roundToInt()
    }

    // 6) Carbohidratos objetivo (resto de calorías → g: kcal/4)
    val objetivoCarbLive: LiveData<Int> = MediatorLiveData<Int>().apply {
        fun recalc() {
            val user = usuarioLive.value ?: return
            val kcal = calcularTargetCalories(user)
            val protG = (user.pesoKg * 2.0).roundToInt()
            val fatG = ((kcal * 0.25) / 9.0).roundToInt()
            val protKcal = protG * 4
            val fatKcal = fatG * 9
            val carbKcal = kcal - (protKcal + fatKcal)
            val carbG = (carbKcal / 4.0).coerceAtLeast(0.0)
            value = carbG.roundToInt()
        }
        addSource(usuarioLive) { recalc() }
    }

    // 7) Borrar una comida de la base local
    fun deleteComidaLocal(comida: ComidaEntity) {
        viewModelScope.launch {
            comidaRepo.deleteComidaLocal(comida)
        }
    }

    // 8) Insertar nueva comida local
    fun insertComida(comida: ComidaEntity) {
        viewModelScope.launch {
            comidaRepo.insertComidaLocal(comida)
        }
    }

    /** Calcula BMR → TDEE → ajuste según objetivo ("mantener","perder","ganar"). */
    private fun calcularTargetCalories(u: Usuario): Int {
        val bmr = if (u.sexo == "H") {
            10 * u.pesoKg + 6.25 * u.alturaCm - 5 * u.edadAnos + 5
        } else {
            10 * u.pesoKg + 6.25 * u.alturaCm - 5 * u.edadAnos - 161
        }
        val tdee = bmr * u.factorActividad
        return when (u.objetivoCalorico.lowercase()) {
            "mantener" -> tdee.roundToInt()
            "perder"   -> (tdee - 300).roundToInt().coerceAtLeast(1200)
            "ganar"    -> (tdee + 250).roundToInt()
            else       -> tdee.roundToInt()
        }
    }

    /** Inicio del día en timestamp (ms) */
    private fun obtenerInicioDelDia(): Long = java.util.Calendar.getInstance().apply {
        set(java.util.Calendar.HOUR_OF_DAY, 0)
        set(java.util.Calendar.MINUTE, 0)
        set(java.util.Calendar.SECOND, 0)
        set(java.util.Calendar.MILLISECOND, 0)
    }.timeInMillis

    /** Final del día en timestamp (ms) */
    private fun obtenerFinDelDia(): Long = java.util.Calendar.getInstance().apply {
        set(java.util.Calendar.HOUR_OF_DAY, 23)
        set(java.util.Calendar.MINUTE, 59)
        set(java.util.Calendar.SECOND, 59)
        set(java.util.Calendar.MILLISECOND, 999)
    }.timeInMillis
}
