package com.example.appentreno1.ui.entreno

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.appentreno1.R

class DetalleEjercicioFragment : Fragment() {

    private var ejercicioId: Long = 0L

    private lateinit var tvNombre: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Recuperamos el argumento 'ejercicioId'
        ejercicioId = arguments?.getLong("ejercicioId") ?: 0L
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Inflamos el layout simplificado
        return inflater.inflate(R.layout.fragment_detalle_ejercicio, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Referencia al TextView del nombre
        tvNombre = view.findViewById(R.id.tvNombreDetalle)

        // Mostrar solo el nombre o ID del ejercicio
        tvNombre.text = "Ejercicio ID: $ejercicioId"

    }
}
