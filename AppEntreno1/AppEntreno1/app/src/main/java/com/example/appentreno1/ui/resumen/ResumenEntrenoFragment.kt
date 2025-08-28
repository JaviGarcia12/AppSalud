// app/src/main/java/com/example/appentreno1/ui/resumen/ResumenEntrenoFragment.kt
package com.example.appentreno1.ui.resumen

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.fragment.app.Fragment
import com.example.appentreno1.R

class ResumenEntrenoFragment : Fragment() {

    private lateinit var tvPorcentajeEntreno: TextView
    private lateinit var tvPorcentajeComidas: TextView
    private lateinit var tvPasosTotales: TextView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_resumen_entreno, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        // Enlazamos los TextView
        tvPorcentajeEntreno = view.findViewById(R.id.tvPorcentajeEntreno)
        tvPorcentajeComidas = view.findViewById(R.id.tvPorcentajeComidas)
        tvPasosTotales    = view.findViewById(R.id.tvPasosTotales)

        // Texto de ejemplo (o lógica que quieras)
        tvPorcentajeEntreno.text = "Entreno: 0%"
        tvPorcentajeComidas.text = "Comidas: 0%"
        tvPasosTotales.text      = "Pasos esta semana: 0"
    }
}
