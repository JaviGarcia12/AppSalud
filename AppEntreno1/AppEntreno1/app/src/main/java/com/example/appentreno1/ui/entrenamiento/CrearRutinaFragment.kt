package com.example.appentreno1.ui.entrenamiento

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.appentreno1.R
import com.example.appentreno1.databinding.FragmentCrearRutinaBinding

class CrearRutinaFragment : Fragment() {

    private var _binding: FragmentCrearRutinaBinding? = null
    private val binding get() = _binding!!

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentCrearRutinaBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnGuardarRutina.setOnClickListener {
            val nombre = binding.etNombreRutina.text.toString().trim()
            if (nombre.isEmpty()) {
                Toast.makeText(requireContext(), "Escribe un nombre", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // ▶ Aquí iría la llamada al ViewModel para insertar en BD:
            // viewModel.insertarRutina(RutinaEntity(nombre = nombre, ...))

            Toast.makeText(requireContext(), "Rutina “$nombre” creada", Toast.LENGTH_SHORT).show()
            findNavController().popBackStack()  // Vuelve a RutinasFragment
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
