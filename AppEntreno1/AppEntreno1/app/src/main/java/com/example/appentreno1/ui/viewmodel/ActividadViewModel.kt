// app/src/main/java/com/example/appentreno1/ui/viewmodel/ActividadViewModel.kt
package com.example.appentreno1.ui.viewmodel

import androidx.lifecycle.*
import com.example.appentreno1.data.repository.HeartRateRepository
import com.example.appentreno1.data.repository.ActivityRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.launch
import java.util.*
import javax.inject.Inject

@HiltViewModel
class ActividadViewModel @Inject constructor(
    private val activityRepo: ActivityRepository,
    private val hrRepo: HeartRateRepository
) : ViewModel() {

    private val _sugerencia = MutableLiveData<String?>()
    val sugerencia: LiveData<String?> = _sugerencia

    fun evaluarDescansoActivo() {
        viewModelScope.launch {
            // Suponemos que RHR se registra cada mañana a las 6 AM.
            // hacemos un rango de tiempo de “hace 3 días hasta ahora”.
            val cal = Calendar.getInstance()
            val end = cal.timeInMillis
            cal.add(Calendar.DAY_OF_YEAR, -3)
            val start = cal.timeInMillis

            val avgRhr = hrRepo.getLast3DaysAverage(start, end)

            // Supongamos que hoy medimos RHR actual (se hubiera insertado antes).
            // Para ejemplo, imaginemos un RHR actual de 55 bpm.
            // En producción, esa lectura vendría del wearable.
            val currentRhr = 55

            if (avgRhr == 0.0) {
                _sugerencia.postValue("Aún no hay suficientes datos de pulsaciones.")
                return@launch
            }

            // Si la RHR actual es 3+ bpm menor al promedio de los 3 días pasados:
            if (currentRhr < avgRhr - 3) {
                _sugerencia.postValue("Tu RHR promedio bajó ${"%.1f".format(avgRhr - currentRhr)} bpm: hoy sería buen día para descanso activo. Prueba 10 min paseo ligero.")
            } else {
                _sugerencia.postValue("RHR estable. ¡A por tu meta de bici! Supera tu última sesión de 30 min")
            }
        }
    }
}
