package com.example.appentreno1.ui.nutricion

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.appentreno1.R
import com.example.appentreno1.ui.adapter.ComidasAdapter
import com.example.appentreno1.ui.viewmodel.ComidasViewModel
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class ComidasFragment : Fragment() {

    private val vm: ComidasViewModel by viewModels()
    private lateinit var rvComidas: RecyclerView
    private lateinit var adapter: ComidasAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_comidas, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        rvComidas = view.findViewById(R.id.rvComidas)
        rvComidas.layoutManager = LinearLayoutManager(requireContext())
        adapter = ComidasAdapter(
            onDelete = { comida ->
                vm.deleteComidaLocal(comida)
                Toast.makeText(requireContext(), "Comida eliminada", Toast.LENGTH_SHORT).show()
            }
        )
        rvComidas.adapter = adapter

        vm.todasComidas.observe(viewLifecycleOwner) { lista ->
            adapter.submitList(lista)
        }
    }
}
