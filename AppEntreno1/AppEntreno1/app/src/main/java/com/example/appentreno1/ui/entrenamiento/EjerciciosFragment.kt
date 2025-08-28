// app/src/main/java/com/example/appentreno1/ui/entrenamiento/EjerciciosFragment.kt
package com.example.appentreno1.ui.entrenamiento

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Spinner
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.appentreno1.R
import com.example.appentreno1.data.local.entity.EjercicioEntity
import com.example.appentreno1.ui.adapter.EntrenoAdapter
import com.example.appentreno1.ui.viewmodel.EjercicioViewModel
import com.example.appentreno1.ui.viewmodel.EntrenoViewModel
import com.google.android.material.button.MaterialButton
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.textfield.TextInputEditText
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class EjerciciosFragment : Fragment() {

    // ViewModel que expone LiveData<List<EjercicioEntity>> y permite borrar/insertar
    private val ejercicioVm: EjercicioViewModel by viewModels()

    // Para cargar recomendaciones
    private val entrenoVm: EntrenoViewModel by viewModels()

    // SafeArgs genera esta propiedad para obtener diaId
    private val args: EjerciciosFragmentArgs by navArgs()

    private lateinit var recyclerEjercicios: RecyclerView
    private lateinit var btnAnalizarTecnica: MaterialButton
    private lateinit var fabAgregarEjercicio: FloatingActionButton

    private var adapter: EntrenoAdapter? = null

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_ejercicios, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 1) Referencias a las vistas
        recyclerEjercicios = view.findViewById(R.id.rvEjercicios)
        btnAnalizarTecnica = view.findViewById(R.id.btnAnalizarTecnica)
        fabAgregarEjercicio = view.findViewById(R.id.fabAgregarEjercicio)

        // 2) Configura el RecyclerView con LinearLayoutManager y un adapter inicial vacío
        recyclerEjercicios.layoutManager = LinearLayoutManager(requireContext())
        adapter = EntrenoAdapter(
            ejercicios = emptyList(),
            recomendaciones = emptyMap()
        ) { /* por ahora no manejamos click aquí */ }
        recyclerEjercicios.adapter = adapter

        // 3) Añade ItemTouchHelper para swipe-to-delete
        ItemTouchHelper(object : ItemTouchHelper.SimpleCallback(
            /* dragDirs */ 0,
            /* swipeDirs */ ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT
        ) {
            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ): Boolean {
                // No necesitamos mover ítems
                return false
            }

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                // Obtenemos la posición deslizada
                val pos = viewHolder.bindingAdapterPosition
                // Extraemos la lista actual desde LiveData
                val listaActual = ejercicioVm.ejercicios.value.orEmpty()
                if (pos in listaActual.indices) {
                    val ejercicioAEliminar = listaActual[pos]
                    // Llamamos al ViewModel para borrar
                    ejercicioVm.deleteEjercicio(ejercicioAEliminar)
                    Toast.makeText(requireContext(),
                        "Ejercicio '${ejercicioAEliminar.nombre}' eliminado",
                        Toast.LENGTH_SHORT).show()
                }
            }
        }).attachToRecyclerView(recyclerEjercicios)

        // 4) Observamos LiveData<List<EjercicioEntity>> que ya filtra por diaId internamente
        ejercicioVm.ejercicios.observe(viewLifecycleOwner) { listaEjercicios ->
            // Actualizamos el adapter con la lista recién emitida y las recomendaciones actuales
            adapter = EntrenoAdapter(
                ejercicios = listaEjercicios,
                recomendaciones = entrenoVm.recomendaciones.value ?: emptyMap()
            ) { ejercicio ->
                // Cuando el usuario pulse un ejercicio, navegamos a SeriesFragment
                // Pasamos tanto ejercicioId como diaId
                val action = EjerciciosFragmentDirections
                    .actionEjerciciosToSeries(
                        ejercicioId = ejercicio.id,
                        diaId = args.diaId
                    )
                findNavController().navigate(action)
            }
            recyclerEjercicios.adapter = adapter

            // Pedimos recomendaciones para cada id de ejercicio
            val ids = listaEjercicios.map { it.id }
            entrenoVm.loadRecomendaciones(ids, "hipertrofia")
        }

        // 5) Observamos el mapa de recomendaciones para volver a inyectarlo en el adapter
        entrenoVm.recomendaciones.observe(viewLifecycleOwner) { mapaRec ->
            // Si ya hay lista de ejercicios, actualizamos el adapter para que muestre las nuevas recomendaciones
            val listaActual = ejercicioVm.ejercicios.value.orEmpty()
            adapter = EntrenoAdapter(
                ejercicios = listaActual,
                recomendaciones = mapaRec
            ) { ejercicio ->
                val action = EjerciciosFragmentDirections
                    .actionEjerciciosToSeries(
                        ejercicioId = ejercicio.id,
                        diaId = args.diaId
                    )
                findNavController().navigate(action)
            }
            recyclerEjercicios.adapter = adapter
        }

        // 6) Botón “Analizar Técnica” → navegamos a AnalisisTecnicaFragment (sin argumentos)
        btnAnalizarTecnica.setOnClickListener {
            findNavController().navigate(R.id.action_ejercicios_to_analisis)
        }

        // 7) FAB “Agregar Ejercicio” → abrimos diálogo
        fabAgregarEjercicio.setOnClickListener {
            mostrarDialogoCrearEjercicio()
        }
    }

    private fun mostrarDialogoCrearEjercicio() {
        // Inflamos el layout dialog_crear_ejercicio.xml, que contiene:
        //    - TextInputEditText con id @+id/etNombreEjercicioDialog
        //    - Spinner con id @+id/spinnerTipoEjercicioDialog
        val dialogView = LayoutInflater.from(requireContext())
            .inflate(R.layout.dialog_crear_ejercicio, null, false)

        val etNombre = dialogView.findViewById<TextInputEditText>(R.id.etNombreEjercicioDialog)
        val spinnerTipo = dialogView.findViewById<Spinner>(R.id.spinnerTipoEjercicioDialog)

        AlertDialog.Builder(requireContext())
            .setTitle("Crear Nuevo Ejercicio")
            .setView(dialogView)
            .setPositiveButton("Aceptar") { dlg, _ ->
                val nombre = etNombre.text?.toString()?.trim().orEmpty()
                // Si tuvieses que usar el tipo:
                // val tipoSeleccionado = spinnerTipo.selectedItem?.toString().orEmpty()

                if (nombre.isEmpty()) {
                    Toast.makeText(requireContext(),
                        "Ingrese un nombre válido", Toast.LENGTH_SHORT).show()
                } else {
                    // Insertamos el ejercicio usando el ViewModel. Al terminar la inserción,
                    // Room disparará la consulta y el LiveData se actualizará automáticamente.
                    ejercicioVm.agregarEjercicio(nombre = nombre, diaId = args.diaId)
                    Toast.makeText(requireContext(),
                        "Ejercicio '$nombre' creado", Toast.LENGTH_SHORT).show()
                    dlg.dismiss()
                }
            }
            .setNegativeButton("Cancelar") { dlg, _ ->
                dlg.dismiss()
            }
            .show()
    }
}
