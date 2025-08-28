// app/src/main/java/com/example/appentreno1/ui/actividad/ActividadFragment.kt
package com.example.appentreno1.ui.actividad

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Button
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.appentreno1.R
import com.github.mikephil.charting.charts.BarChart
import com.github.mikephil.charting.charts.PieChart
import com.github.mikephil.charting.components.Legend
import com.github.mikephil.charting.data.*
import com.github.mikephil.charting.formatter.ValueFormatter
import java.util.*

class ActividadFragment : Fragment() {

    // Vistas del layout
    private lateinit var tvPorcentajeEntreno: TextView
    private lateinit var tvPorcentajeComidas: TextView
    private lateinit var tvPasosTotales: TextView
    private lateinit var bcPasosSemana: BarChart
    private lateinit var pieChartActividad: PieChart
    private lateinit var tvSugerenciaActividad: TextView
    private lateinit var btnGestionarCuenta: Button

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflamos el XML que definiste
        return inflater.inflate(R.layout.fragment_resumen_actividad, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 1) Referenciamos todas las vistas mediante findViewById
        tvPorcentajeEntreno = view.findViewById(R.id.tvPorcentajeEntreno)
        tvPorcentajeComidas = view.findViewById(R.id.tvPorcentajeComidas)
        tvPasosTotales = view.findViewById(R.id.tvPasosTotales)
        bcPasosSemana = view.findViewById(R.id.bcPasosSemana)
        pieChartActividad = view.findViewById(R.id.pieChartActividad)
        tvSugerenciaActividad = view.findViewById(R.id.tvSugerenciaActividad)
        btnGestionarCuenta = view.findViewById(R.id.btnGestionarCuenta)

        // 2) Inicializamos la UI con datos de ejemplo
        cargarDatosDeEjemplo()
    }

    private fun cargarDatosDeEjemplo() {
        // --- a) Porcentaje de entrenamiento y comidas (ejemplo estático) ---
        tvPorcentajeEntreno.text = "Entreno: 75%"
        tvPorcentajeComidas.text = "Comidas: 60%"

        // --- b) Pasos totales de la semana (ejemplo) ---
        val pasosTotalesSemana =  12458  // ejemplo
        tvPasosTotales.text = "Pasos esta semana: $pasosTotalesSemana"

        // --- c) BarChart con pasos por día de la semana ---
        setupBarChart()

        // --- d) PieChart con distribución de actividad ---
        setupPieChart()

        // --- e) Sugerencia basada en pulsaciones en reposo (texto estático de ejemplo) ---
        tvSugerenciaActividad.text =
            "Tu RHR promedio bajó 4 bpm: hoy sería buen día para descanso activo. Prueba 10 min paseo ligero."

        // --- f) Botón “Gestionar cuenta” (ejemplo de click) ---
        btnGestionarCuenta.setOnClickListener {
            // Aquí puedes navegar a la pantalla de gestión de cuenta
            // Por ahora mostramos un Toast o simplemente dejamos vacío
            // Toast.makeText(requireContext(), "Gestionar cuenta pulsado", Toast.LENGTH_SHORT).show()
        }
    }

    // Configura bcPasosSemana con datos ficticios: Lunes a Domingo
    private fun setupBarChart() {
        // Fecha inicial de ejemplo (Lunes). En producción, calcula de forma dinámica.
        // Aquí usaremos valores arbitrarios de pasos para 7 días.
        val diasSemana = listOf("Lun", "Mar", "Mié", "Jue", "Vie", "Sáb", "Dom")
        val pasosDatos = listOf(1800f, 2500f, 3200f, 2900f, 4100f, 3500f, 1800f)

        // Creamos la lista de BarEntry (x = índice del día, y = pasos)
        val entries = mutableListOf<BarEntry>()
        for (i in pasosDatos.indices) {
            entries.add(BarEntry(i.toFloat(), pasosDatos[i]))
        }

        // Dataset y configuración básica
        val dataSet = BarDataSet(entries, "Pasos por día").apply {
            color = Color.parseColor("#4CAF50") // verde
            valueTextSize = 12f
            valueTextColor = Color.BLACK
        }

        // ValueFormatter para mostrar los días en el eje X
        bcPasosSemana.xAxis.apply {
            granularity = 1f
            setDrawGridLines(false)
            setDrawAxisLine(true)
            position = com.github.mikephil.charting.components.XAxis.XAxisPosition.BOTTOM
            valueFormatter = object : ValueFormatter() {
                override fun getFormattedValue(value: Float): String {
                    val index = value.toInt()
                    return if (index >= 0 && index < diasSemana.size) {
                        diasSemana[index]
                    } else {
                        ""
                    }
                }
            }
        }

        // Eliminamos el eje derecho
        bcPasosSemana.axisRight.isEnabled = false

        // Datos finales
        val data = BarData(dataSet)
        data.barWidth = 0.6f // grosor de cada barra

        // Asignamos y refrescamos
        bcPasosSemana.data = data
        bcPasosSemana.description.isEnabled = false
        bcPasosSemana.animateY(600)
        bcPasosSemana.invalidate()
    }

    // Configura pieChartActividad con valores ficticios
    private fun setupPieChart() {
        // Ejemplo de porcentaje de tiempo (en minutos) en cada tipo de actividad
        // En producción, obtén esto desde tu repositorio o ViewModel
        val sedentario =  40f
        val caminando   =  30f
        val corriendo   =  20f
        val bicicleta   =  10f

        val entries = listOf(
            PieEntry(sedentario, "Sedentario"),
            PieEntry(caminando,   "Caminando"),
            PieEntry(corriendo,   "Corriendo"),
            PieEntry(bicicleta,   "Bicicleta")
        )

        val dataSet = PieDataSet(entries, "").apply {
            // Paleta de cuatro colores
            colors = listOf(
                Color.parseColor("#EF5350"), // Sedentario → rojo claro
                Color.parseColor("#FFA726"), // Caminando   → naranja
                Color.parseColor("#66BB6A"), // Corriendo   → verde
                Color.parseColor("#29B6F6")  // Bicicleta   → azul
            )
            valueTextSize = 12f
            valueTextColor = Color.WHITE
            sliceSpace = 2f
        }

        // Formato de porcentaje con 1 decimal
        val pieData = PieData(dataSet).apply {
            setValueFormatter(object : ValueFormatter() {
                override fun getFormattedValue(value: Float): String {
                    return String.format(Locale.getDefault(), "%.1f%%", value)
                }
            })
        }

        pieChartActividad.apply {
            data = pieData
            setUsePercentValues(true)
            description.isEnabled = false
            isRotationEnabled = false
            setDrawEntryLabels(false) // no muestra etiquetas directamente sobre rebanadas
            legend.orientation = Legend.LegendOrientation.VERTICAL
            legend.verticalAlignment = Legend.LegendVerticalAlignment.CENTER
            legend.horizontalAlignment = Legend.LegendHorizontalAlignment.RIGHT
            legend.isWordWrapEnabled = true
            setHoleRadius(40f)
            setTransparentCircleAlpha(0)
            animateY(800)
            invalidate()
        }
    }
}
