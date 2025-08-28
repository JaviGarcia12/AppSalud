// app/src/main/java/com/example/appentreno1/ui/entrenamiento/SeriesFragment.kt
package com.example.appentreno1.ui.entrenamiento

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.appentreno1.R
import com.example.appentreno1.data.local.entity.SerieEntity
import com.example.appentreno1.ui.adapter.SerieAdapter
import com.example.appentreno1.ui.viewmodel.SerieViewModel
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.textfield.TextInputEditText
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class SeriesFragment : Fragment() {

    private val viewModel: SerieViewModel by viewModels()
    private lateinit var adapter: SerieAdapter
    private lateinit var rv: RecyclerView
    private lateinit var fabAgregarSerie: FloatingActionButton

    // Recibe ejercicioId: Long Y diaId: Long desde SafeArgs
    private val args: SeriesFragmentArgs by navArgs()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_series, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 1) Referencias a RecyclerView y FloatingActionButton
        rv = view.findViewById(R.id.rvSeries)
        fabAgregarSerie = view.findViewById(R.id.fabAgregarSerie)

        // 2) Configurar el adaptador
        adapter = SerieAdapter(
            onLongClick = { serie ->
                Toast.makeText(
                    requireContext(),
                    "Long click en serie id=${serie.id}",
                    Toast.LENGTH_SHORT
                ).show()
            },
            onDelete = { serie ->
                viewModel.deleteSerie(serie)
                Toast.makeText(requireContext(), "Serie eliminada", Toast.LENGTH_SHORT).show()
            }
        )

        rv.layoutManager = LinearLayoutManager(requireContext())
        rv.adapter = adapter

        // 3) Swipe-to-delete
        ItemTouchHelper(object : ItemTouchHelper.SimpleCallback(
            0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT
        ) {
            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ) = false

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val serie = adapter.currentList[viewHolder.bindingAdapterPosition]
                viewModel.deleteSerie(serie)
                Toast.makeText(requireContext(), "Serie eliminada", Toast.LENGTH_SHORT).show()
            }
        }).attachToRecyclerView(rv)

        // 4) Observar LiveData<List<SerieEntity>>
        viewModel.seriesDeEjercicio(args.ejercicioId).observe(viewLifecycleOwner) { lista ->
            adapter.submitList(lista)
        }

        // 5) Al pulsar FAB: mostrar diálogo de creación de serie
        fabAgregarSerie.setOnClickListener {
            mostrarDialogoCrearSerie()
        }
    }

    /**
     * Infla “dialog_crear_serie.xml” y busca los EditText dentro del diálogo.
     * Luego, crea la SerieEntity incluyendo diaId = args.diaId.
     */
    private fun mostrarDialogoCrearSerie() {
        val dialogView = LayoutInflater.from(requireContext())
            .inflate(R.layout.dialog_crear_serie, null, false)

        val etPeso = dialogView.findViewById<TextInputEditText>(R.id.etPesoSerie)
        val etReps = dialogView.findViewById<TextInputEditText>(R.id.etRepsSerie)
        val etIntensidad = dialogView.findViewById<TextInputEditText>(R.id.etIntensidadSerie)

        AlertDialog.Builder(requireContext())
            .setTitle("Crear Nueva Serie")
            .setView(dialogView)
            .setPositiveButton("Aceptar") { dlg, _ ->
                val pesoStr = etPeso.text?.toString()?.trim().orEmpty()
                val repsStr = etReps.text?.toString()?.trim().orEmpty()
                val intensidadStr = etIntensidad.text?.toString()?.trim().orEmpty()

                if (pesoStr.isEmpty() || repsStr.isEmpty() || intensidadStr.isEmpty()) {
                    Toast.makeText(
                        requireContext(),
                        "Completa todos los campos",
                        Toast.LENGTH_SHORT
                    ).show()
                } else {
                    val peso = pesoStr.toFloatOrNull() ?: 0f
                    val reps = repsStr.toIntOrNull() ?: 0
                    val intensidad = intensidadStr

                    // Aquí le pasamos DH: ejercicioId y díaId
                    val nuevaSerie = SerieEntity(
                        ejercicioId = args.ejercicioId,
                        diaId = args.diaId,           // ← imprescindible
                        peso = peso,
                        repeticiones = reps,
                        intensidad = intensidad
                    )
                    viewModel.insertSerie(nuevaSerie)
                    Toast.makeText(requireContext(), "Serie creada", Toast.LENGTH_SHORT).show()
                    dlg.dismiss()
                }
            }
            .setNegativeButton("Cancelar") { dlg, _ ->
                dlg.dismiss()
            }
            .show()
    }
}
