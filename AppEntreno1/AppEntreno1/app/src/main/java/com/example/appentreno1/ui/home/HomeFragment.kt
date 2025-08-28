// app/src/main/java/com/example/appentreno1/ui/home/HomeFragment.kt
package com.example.appentreno1.ui.home

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.appentreno1.R

/**
 * HomeFragment se usa como punto de entrada,
 * pero redirigimos inmediatamente a RutinasFragment
 * para que “Rutinas” sea la pantalla principal visible.
 */
class HomeFragment : Fragment() {

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        // Aquí no inflamos un layout, simplemente redirigimos:
        findNavController().navigate(R.id.rutinasFragment)
        return super.onCreateView(inflater, container, savedInstanceState)
    }
}
