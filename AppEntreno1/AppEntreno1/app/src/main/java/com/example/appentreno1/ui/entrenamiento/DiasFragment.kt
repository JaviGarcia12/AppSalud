// app/src/main/java/com/example/appentreno1/ui/entrenamiento/DiasFragment.kt
package com.example.appentreno1.ui.entrenamiento

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import androidx.navigation.fragment.navArgs
import androidx.recyclerview.widget.ItemTouchHelper
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.appentreno1.R
import com.example.appentreno1.data.local.entity.DiaEntity
import com.example.appentreno1.ui.adapter.DiaAdapter
import com.example.appentreno1.ui.viewmodel.DiaViewModel
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.textfield.TextInputEditText
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class DiasFragment : Fragment() {

    private val vm: DiaViewModel by viewModels()
    private lateinit var adapter: DiaAdapter
    private lateinit var rv: RecyclerView
    private lateinit var fabAgregarDia: FloatingActionButton

    // Recibe rutinaId: Long desde SafeArgs
    private val args: DiasFragmentArgs by navArgs()

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_dias, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 1) Referencias a RecyclerView y FAB
        rv = view.findViewById(R.id.rvDias)
        fabAgregarDia = view.findViewById(R.id.fabAgregarDia)

        // 2) Configurar el Adapter y RecyclerView
        adapter = DiaAdapter(
            onClick = { dia ->
                // Navegar a EjerciciosFragment pasando dia.id
                val action = DiasFragmentDirections
                    .actionDiasToEjercicios(diaId = dia.id)
                findNavController().navigate(action)
            },
            onDelete = { dia ->
                vm.deleteDia(dia)
                Toast.makeText(requireContext(), "Día eliminado", Toast.LENGTH_SHORT).show()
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
                val dia = adapter.currentList[viewHolder.bindingAdapterPosition]
                vm.deleteDia(dia)
                Toast.makeText(requireContext(), "Día eliminado", Toast.LENGTH_SHORT).show()
            }
        }).attachToRecyclerView(rv)

        // 4) Observar LiveData<List<DiaEntity>>
        vm.diasDeRutina(args.rutinaId).observe(viewLifecycleOwner) { lista ->
            adapter.submitList(lista)
        }

        // 5) Al pulsar FAB: mostrar diálogo para crear un nuevo día
        fabAgregarDia.setOnClickListener {
            mostrarDialogoCrearDia()
        }
    }

    private fun mostrarDialogoCrearDia() {
        val dialogView = LayoutInflater.from(requireContext())
            .inflate(R.layout.dialog_crear_dia, null, false)

        val etNombre = dialogView.findViewById<TextInputEditText>(R.id.etNombreDia)

        androidx.appcompat.app.AlertDialog.Builder(requireContext())
            .setTitle("Crear Nuevo Día")
            .setView(dialogView)
            .setPositiveButton("Aceptar") { dlg, _ ->
                val nombre = etNombre.text?.toString()?.trim().orEmpty()
                if (nombre.isEmpty()) {
                    Toast.makeText(requireContext(),
                        "Ingrese un nombre válido", Toast.LENGTH_SHORT).show()
                } else {
                    val nuevoDia = DiaEntity(
                        nombre = nombre,
                        fechaTimestamp = System.currentTimeMillis(),
                        rutinaId = args.rutinaId
                    )
                    vm.insertDia(nuevoDia)
                    Toast.makeText(requireContext(),
                        "Día creado", Toast.LENGTH_SHORT).show()
                    dlg.dismiss()
                }
            }
            .setNegativeButton("Cancelar") { dlg, _ ->
                dlg.dismiss()
            }
            .show()
    }
}
