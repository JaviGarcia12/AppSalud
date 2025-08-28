package com.example.appentreno1.ui.entrenamiento

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import com.example.appentreno1.databinding.FragmentResumenActividadBinding
import com.example.appentreno1.ui.viewmodel.ResumenActividadViewModel
import com.github.mikephil.charting.data.BarData
import com.github.mikephil.charting.data.BarDataSet
import com.github.mikephil.charting.data.BarEntry
import com.github.mikephil.charting.data.PieData
import com.github.mikephil.charting.data.PieDataSet
import com.github.mikephil.charting.data.PieEntry
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ActividadFisicaFragment : Fragment() {

    private var _binding: FragmentResumenActividadBinding? = null
    private val binding get() = _binding!!
    private val vm: ResumenActividadViewModel by viewModels()

    companion object {
        private const val DAY_MS = 1000L * 60 * 60 * 24
    }

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ) = FragmentResumenActividadBinding.inflate(inflater, container, false)
        .also { _binding = it }
        .root

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupObservers()
        vm.cargarDatosSemana()

        binding.btnGuardarSueno.setOnClickListener {
            val text = binding.etSueno.text.toString().trim()
            val valor = text.toIntOrNull()?.coerceIn(0, 100) ?: 0
            vm.guardarSueno(valor)
        }
    }

    private fun setupObservers() {
        // 1) Total y BarChart de pasos (usa ActividadFisicaEntity.pasos)
        vm.actividadesSemana.observe(viewLifecycleOwner, Observer { list ->
            if (list.isNullOrEmpty()) {
                binding.tvPasosTotales.text = "0 pasos"
                binding.bcPasosSemana.clear()
                return@Observer
            }
            val total = list.fold(0L) { acc, it -> acc + it.pasos }
            binding.tvPasosTotales.text = "$total pasos"

            val byDay = list.groupBy { item ->
                ((item.fecha/ DAY_MS) % 7).toInt()
            }
            val entries = (0..6).map { day ->
                val sum = byDay[day]?.fold(0L) { a, b -> a + b.pasos } ?: 0L
                BarEntry(day.toFloat(), sum.toFloat())
            }
            val ds = BarDataSet(entries, "Pasos/Día").apply {
                color = requireContext().getColor(com.example.appentreno1.R.color.colorPrimary)
                valueTextSize = 12f
            }
            binding.bcPasosSemana.apply {
                data = BarData(ds)
                description.isEnabled = false
                axisRight.isEnabled = false
                animateY(800)
                invalidate()
            }
        })

        // 2) PieChart de tipos de actividad
        vm.activityCounts.observe(viewLifecycleOwner, Observer { counts ->
            if (counts.isNullOrEmpty()) {
                binding.pieChartActividad.visibility = View.GONE
                binding.tvSugerenciaActividad.visibility = View.VISIBLE
                return@Observer
            }
            val pieEntries = counts.map { c ->
                PieEntry(c.count.toFloat(), c.type.name.lowercase().replaceFirstChar { it.uppercase() })
            }
            val ds = PieDataSet(pieEntries, "").apply {
                sliceSpace = 4f
                valueTextSize = 12f
                colors = listOf(
                    requireContext().getColor(com.example.appentreno1.R.color.grey_light),
                    requireContext().getColor(com.example.appentreno1.R.color.colorPrimary),
                    requireContext().getColor(com.example.appentreno1.R.color.teal_700),
                    requireContext().getColor(com.example.appentreno1.R.color.orange_500)
                )
            }
            binding.pieChartActividad.apply {
                data = PieData(ds)
                description.isEnabled = false
                legend.isEnabled = true
                setUsePercentValues(true)
                animateX(800)
                visibility = View.VISIBLE
                invalidate()
            }
            binding.tvSugerenciaActividad.visibility = View.GONE
        })

        // 3) Sueño
        vm.sueno.observe(viewLifecycleOwner, Observer { porc ->
            binding.tvPorcentajeSueno.text = "Sueño: $porc%"
            binding.circularProgressSueno.setProgressCompat(porc, true)
        })
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
