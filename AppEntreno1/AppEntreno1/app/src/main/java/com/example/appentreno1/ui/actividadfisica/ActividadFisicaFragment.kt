// app/src/main/java/com/example/appentreno1/ui/actividadfisica/ActividadFisicaFragment.kt
package com.example.appentreno1.ui.actividadfisica

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import com.example.appentreno1.R
import com.example.appentreno1.databinding.FragmentResumenActividadBinding
import com.example.appentreno1.ui.viewmodel.ResumenActividadViewModel
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry

class ActividadFisicaFragment : Fragment() {

    private var _binding: FragmentResumenActividadBinding? = null
    private val binding get() = _binding!!

    // ViewModel que obtendrá datos de pasos, actividades, etc.
    private val viewModel: ResumenActividadViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflamos el layout usando ViewBinding
        _binding = FragmentResumenActividadBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 1) Observamos LiveData de "pasos totales" y "conteo de actividades"
        setupObservers()

        // 2) Solicitamos cargar datos de la última semana
        viewModel.cargarDatosSemana()

        // 3) Configuramos el click del botón "Gestionar cuenta" (puedes navegar a otro fragmento)
        binding.btnGestionarCuenta.setOnClickListener {
            // Aquí, por ejemplo, podrías hacer:
            // findNavController().navigate(R.id.action_actividadFisicaFragment_to_gestionCuentaFragment)
            // O simplemente mostrar un Toast:
            // Toast.makeText(requireContext(), "Ir a gestionar cuenta…", Toast.LENGTH_SHORT).show()
        }
    }

    private fun setupObservers() {
        // 1) PASOS TOTALES y gráfico de barras "bcPasosSemana"
        viewModel.actividadesSemana.observe(viewLifecycleOwner, Observer { actividades ->

            // Aquí agruparemos por día (0..6) dentro de la última semana.


            if (actividades.isEmpty()) {
                binding.tvPasosTotales.text = "0 pasos"
                binding.bcPasosSemana.clear()
                return@Observer
            }

            // 1.a) Calcular pasos totales
            val totalPasos = actividades.sumOf { it.pasos.toLong() } // if "pasos" es Int
            binding.tvPasosTotales.text = "$totalPasos pasos"

            // 1.b) Construir lista de BarEntry (índice 0..6)
            //    Suponemos que "actividades" ya contiene los últimos 7 días. Si no, hay que agrupar por día.
            //    Para este ejemplo, haremos un map muy simple: día de la semana → sumatoria de pasos.
            val diasAgrupados = actividades.groupBy { act ->
                // Devuelve el día (0..6) relativas a la semana; aquí lo simplificamos:
                // Por simplicidad, usaremos modulo (este is solo demo):
                // Por ejemplo: (ordenar por fecha y tomar i % 7), pero deberías usar Calendar.DAY_OF_WEEK
                ( ( (act.fecha / (1000L * 60 * 60 * 24)) ) % 7 ).toInt()
            }

            val barEntries = mutableListOf<BarEntry>()
            for (i in 0..6) {
                val pasosDelDia = diasAgrupados[i]?.sumOf { it.pasos.toLong() } ?: 0L
                barEntries.add(BarEntry(i.toFloat(), pasosDelDia.toFloat()))
            }

            val barDataSet = BarDataSet(barEntries, "Pasos por día")
            barDataSet.color = requireContext().getColor(R.color.colorPrimary)
            barDataSet.valueTextSize = 12f

            binding.bcPasosSemana.apply {
                data = BarData(barDataSet)
                description.isEnabled = false
                axisRight.isEnabled = false
                animateY(800)
                invalidate()
            }
        })

        // 2) DISTRIBUCIÓN DE ACTIVIDADES (PieChart)
        viewModel.activityCounts.observe(viewLifecycleOwner, Observer { listaCounts ->
            if (listaCounts.isEmpty()) {
                // No hay datos de actividad → mostrar sugerencia y ocultar gráfico
                binding.pieChartActividad.visibility = View.GONE
                binding.tvSugerenciaActividad.visibility = View.VISIBLE
                return@Observer
            }

            // Construimos PieEntry por cada tipo
            val pieEntries = listaCounts.map { countObj ->
                // countObj.type es un enum ActivityType (ej.: SEDENTARIO, CAMINANDO, CORRIENDO, BICICLETA)
                // countObj.count es la cantidad absoluta de muestras. Tú puedes transformarlo a porcentaje.
                PieEntry(countObj.count.toFloat(), countObj.type.name.lowercase().capitalize())
            }

            val pieDataSet = PieDataSet(pieEntries, "")
            pieDataSet.sliceSpace = 4f
            pieDataSet.valueTextSize = 12f

            // Usamos colores distintos
            val colors = listOf(
                requireContext().getColor(R.color.grey_light),
                requireContext().getColor(R.color.colorPrimary),
                requireContext().getColor(R.color.teal_700),
                requireContext().getColor(R.color.orange_500)
            )
            pieDataSet.colors = colors

            binding.pieChartActividad.apply {
                data = PieData(pieDataSet)
                description.isEnabled = false
                legend.isEnabled = true
                setUsePercentValues(true)
                animateX(800)
                visibility = View.VISIBLE
                invalidate()
            }
            // Si hay datos, ocultamos la sugerencia
            binding.tvSugerenciaActividad.visibility = View.GONE
        })

        // 3) NIVEL DE CUMPLIMIENTO (CircularProgressIndicator)
        //    Supongamos que tienes en tu Repositorio datos de cuántos días/ejercicios cumplidos,
        //    y cuántas comidas cumplidas. En este ejemplo, dejaremos un valor fijo (por demo):
        //
        //    Puedes observar un LiveData adicional, algo como "porcentajeCumplimientoEntreno"
        //    y "porcentajeCumplimientoComidas" en tu ViewModel, y luego hacer:
        //       binding.tvPorcentajeEntreno.text = "Entreno: $porcEntreno%"
        //       binding.circularProgressEntreno.progress = porcEntreno
        //
        //    Aquí solo demostraré cómo actualizar esos dos TextViews a modo de placeholder:

        // Ejemplo estático (para que al menos compile y muestre algo):
        binding.tvPorcentajeEntreno.text = "Entreno: 75%"
        binding.tvPorcentajeComidas.text = "Comidas: 60%"

        // Si también quisieras animar los indicadores circulares, podrías hacer:
        binding.tvPorcentajeEntreno.post {
            binding.tvPorcentajeEntreno.text = "Entreno: 75%"
            binding.tvPorcentajeComidas.text = "Comidas: 60%"
            // binding.circularProgressEntreno.setProgressCompat(75, true) // si lo hubieras nombrado
            // binding.circularProgressComidas.setProgressCompat(60, true)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
