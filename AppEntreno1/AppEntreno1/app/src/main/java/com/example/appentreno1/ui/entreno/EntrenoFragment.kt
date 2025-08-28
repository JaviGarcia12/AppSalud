// app/src/main/java/com/example/appentreno1/ui/entreno/EntrenoFragment.kt
package com.example.appentreno1.ui.entreno

import android.app.AlertDialog
import android.content.DialogInterface
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.RadioButton
import android.widget.RadioGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.appentreno1.R
import com.example.appentreno1.data.local.entity.EjercicioEntity
import com.example.appentreno1.ui.adapter.EntrenoAdapter
import com.example.appentreno1.ui.viewmodel.EntrenoViewModel
import com.example.appentreno1.ui.viewmodel.EjercicioViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class EntrenoFragment : Fragment() {

    private val ejercicioVm: EjercicioViewModel by viewModels()
    private val entrenoVm: EntrenoViewModel by viewModels()

    private lateinit var recyclerEjercicios: RecyclerView
    private var adapter: EntrenoAdapter? = null

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_entreno, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        recyclerEjercicios = view.findViewById(R.id.rvEjercicios)
        recyclerEjercicios.layoutManager = LinearLayoutManager(requireContext())

        // 1) Inicializamos adapter con lista vacía
        adapter = EntrenoAdapter(emptyList(), emptyMap()) { ejercicio ->
            navegarADetalle(ejercicio.id)
        }
        recyclerEjercicios.adapter = adapter

        // 2) Observamos lista REAL de EjercicioEntity desde la BD
        ejercicioVm.ejerciciosLive.observe(viewLifecycleOwner) { lista ->
            // Cuando cambian los ejercicios, actualizamos el adapter
            adapter = EntrenoAdapter(lista, emptyMap()) { ejercicio ->
                navegarADetalle(ejercicio.id)
            }
            recyclerEjercicios.adapter = adapter

            // Y pedimos recomendaciones para TODOS ellos (objetivo fijo “hipertrofia”)
            val ids = lista.map { it.id }
            entrenoVm.loadRecomendaciones(ids, "hipertrofia")
        }

        // 3) Observamos recomendaciones y actualizamos el adapter
        entrenoVm.recomendaciones.observe(viewLifecycleOwner) { mapaRec ->
            ejercicioVm.ejerciciosLive.value?.let { lista ->
                adapter = EntrenoAdapter(lista, mapaRec) { ejercicio ->
                    navegarADetalle(ejercicio.id)
                }
                recyclerEjercicios.adapter = adapter
            }
        }

        // 4) Pedimos nivel de recuperación con diálogo, igual que antes
        pedirNivelRecuperacion()
    }

    /** Navega a DetalleEjercicioFragment, pasándole el ID en el bundle. */
    private fun navegarADetalle(ejercicioId: Long) {
        val bundle = Bundle().apply { putLong("ejercicioId", ejercicioId) }
        findNavController().navigate(
            R.id.action_ejercicios_to_detalleEjercicio,
            bundle
        )
    }

    private fun pedirNivelRecuperacion() {
        val dialogLayout = LinearLayout(requireContext()).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 16, 32, 16)
        }
        val radioGroup = RadioGroup(requireContext()).apply {
            orientation = RadioGroup.VERTICAL
            for (i in 1..5) {
                val rb = RadioButton(requireContext()).apply {
                    id = i
                    text = "$i"
                    textSize = 18f
                }
                addView(rb)
            }
        }
        dialogLayout.addView(radioGroup)

        AlertDialog.Builder(requireContext())
            .setTitle("Nivel de recuperación")
            .setMessage("¿Cómo te sientes hoy? (1 = Muy fatigado … 5 = Muy recuperado)")
            .setView(dialogLayout)
            .setPositiveButton("Guardar") { _: DialogInterface, _: Int ->
                val nivel = radioGroup.checkedRadioButtonId
                if (nivel in 1..5) {
                    Toast.makeText(
                        requireContext(),
                        "Nivel de recuperación: $nivel",
                        Toast.LENGTH_SHORT
                    ).show()
                } else {
                    Toast.makeText(
                        requireContext(),
                        "Selecciona un nivel del 1 al 5",
                        Toast.LENGTH_SHORT
                    ).show()
                    pedirNivelRecuperacion()
                }
            }
            .setCancelable(false)
            .show()
    }
}
