// app/src/main/java/com/example/appentreno1/ui/entrenamiento/RutinasFragment.kt
package com.example.appentreno1.ui.entrenamiento

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.appentreno1.R
import com.example.appentreno1.data.local.entity.RutinaEntity
import com.example.appentreno1.ui.adapter.RutinaAdapter
import com.example.appentreno1.ui.viewmodel.RutinaViewModel
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.textfield.TextInputEditText
import dagger.hilt.android.AndroidEntryPoint
import java.time.LocalDate
import java.time.format.TextStyle
import java.util.Locale

@AndroidEntryPoint
class RutinasFragment : Fragment() {

    private val vm: RutinaViewModel by viewModels()
    private lateinit var adapter: RutinaAdapter
    private lateinit var rv: RecyclerView
    private lateinit var fabAgregarRutina: FloatingActionButton
    private lateinit var emptyState: View

    private lateinit var tvDiaSemana: TextView
    private lateinit var tvRutinaHoy: TextView

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?, savedInstanceState: Bundle?
    ): View =
        inflater.inflate(R.layout.fragment_rutinas, container, false)

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Vistas
        rv               = view.findViewById(R.id.rvRutinas)
        fabAgregarRutina = view.findViewById(R.id.fabAgregarRutina)
        emptyState       = view.findViewById(R.id.emptyStateRutinas)
        tvDiaSemana      = view.findViewById(R.id.tvDiaSemana)
        tvRutinaHoy      = view.findViewById(R.id.tvRutinaHoy)

        // Mostrar día de la semana
        val hoy = LocalDate.now()
        val nombreDia = hoy.dayOfWeek
            .getDisplayName(TextStyle.FULL, Locale("es"))
            .replaceFirstChar { it.uppercase() }
        tvDiaSemana.text = "Hoy es $nombreDia"

        // Adapter y RecyclerView
        adapter = RutinaAdapter(
            onClick = { rutina ->
                val action = RutinasFragmentDirections
                    .actionRutinasToDias(rutina.id)
                findNavController().navigate(action)
            },
            onDelete = { rutina ->
                vm.deleteRutina(rutina)
                Toast.makeText(requireContext(), "Rutina eliminada", Toast.LENGTH_SHORT).show()
            }
        )
        rv.layoutManager = LinearLayoutManager(requireContext())
        rv.adapter = adapter

        // Swipe to delete
        ItemTouchHelper(object : ItemTouchHelper.SimpleCallback(
            0, ItemTouchHelper.LEFT or ItemTouchHelper.RIGHT
        ) {
            override fun onMove(
                recyclerView: RecyclerView,
                viewHolder: RecyclerView.ViewHolder,
                target: RecyclerView.ViewHolder
            ) = false

            override fun onSwiped(viewHolder: RecyclerView.ViewHolder, direction: Int) {
                val rutina = adapter.currentList[viewHolder.bindingAdapterPosition]
                vm.deleteRutina(rutina)
                Toast.makeText(requireContext(), "Rutina eliminada", Toast.LENGTH_SHORT).show()
            }
        }).attachToRecyclerView(rv)

        // Observar rutinas
        vm.rutinas.observe(viewLifecycleOwner) { lista ->
            adapter.submitList(lista)
            if (lista.isEmpty()) {
                emptyState.visibility = View.VISIBLE
                rv.visibility = View.GONE
                tvRutinaHoy.text = ""
            } else {
                emptyState.visibility = View.GONE
                rv.visibility = View.VISIBLE

                // Mostrar la primera rutina como "de hoy"
                val primera = lista[0]
                tvRutinaHoy.text = "Rutina de hoy: ${primera.nombre}"
            }
        }

        // Crear nueva rutina
        fabAgregarRutina.setOnClickListener { mostrarDialogoTipoRutina() }
    }

    private fun mostrarDialogoTipoRutina() {
        val opciones = listOf(
            "Rutina Personalizada",
            "Plantilla PPL (6 días)",
            "Plantilla Torso-Pierna (4 días)",
            "Plantilla Full Body (3 días)"
        )
        AlertDialog.Builder(requireContext())
            .setTitle("Selecciona tipo de rutina")
            .setItems(opciones.toTypedArray()) { dlg, which ->
                when (which) {
                    0 -> mostrarDialogoCrearRutinaPersonalizada()
                    1 -> crearRutinaPPL()
                    2 -> crearRutinaTorsoPierna()
                    3 -> crearRutinaFullBody()
                }
                dlg.dismiss()
            }
            .show()
    }

    private fun mostrarDialogoCrearRutinaPersonalizada() {
        val dialogView = layoutInflater.inflate(R.layout.dialog_crear_rutina, null, false)
        val etNombre = dialogView.findViewById<TextInputEditText>(R.id.etNombreRutinaDialog)
        AlertDialog.Builder(requireContext())
            .setTitle("Crear Rutina Personalizada")
            .setView(dialogView)
            .setPositiveButton("Aceptar") { dlg, _ ->
                val nombre = etNombre.text?.toString()?.trim().orEmpty()
                if (nombre.isBlank()) {
                    Toast.makeText(requireContext(), "Ingresa un nombre válido", Toast.LENGTH_SHORT).show()
                } else {
                    vm.insertarRutinaPersonalizada(nombre)
                    Toast.makeText(requireContext(), "Rutina creada", Toast.LENGTH_SHORT).show()
                    dlg.dismiss()
                }
            }
            .setNegativeButton("Cancelar") { dlg, _ -> dlg.dismiss() }
            .show()
    }

    private fun crearRutinaPPL() {
        val dias = listOf(
            "Push (Pecho+Hombros+Tríceps)", "Pull (Espalda+Bíceps)",
            "Legs (Cuádriceps+Femoral+Glúteos)", "Push (Pecho+Hombros+Tríceps)",
            "Pull (Espalda+Bíceps)", "Legs (Cuádriceps+Femoral+Glúteos)"
        )
        vm.insertarRutinaPredefinida("PPL", dias)
        Toast.makeText(requireContext(), "Plantilla PPL creada", Toast.LENGTH_SHORT).show()
    }

    private fun crearRutinaTorsoPierna() {
        val dias = listOf("Torso 1", "Pierna 1", "Torso 2", "Pierna 2")
        vm.insertarRutinaPredefinida("Torso-Pierna", dias)
        Toast.makeText(requireContext(), "Plantilla Torso-Pierna creada", Toast.LENGTH_SHORT).show()
    }

    private fun crearRutinaFullBody() {
        val dias = listOf("Full Body A", "Full Body B", "Full Body C")
        vm.insertarRutinaPredefinida("Full Body", dias)
        Toast.makeText(requireContext(), "Plantilla Full Body creada", Toast.LENGTH_SHORT).show()
    }

    override fun onDestroyView() {
        super.onDestroyView()
        // Limpieza si usas ViewBinding
    }
}
