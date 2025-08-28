// app/src/main/java/com/example/appentreno1/ui/splash/SplashFragment.kt
package com.example.appentreno1.ui.splash

import android.content.Context
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.fragment.app.Fragment
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.navigation.fragment.findNavController
import com.example.appentreno1.R

class SplashFragment : Fragment() {

    // Nombre de SharedPreferences y clave interna:
    private val PREFS_NAME = "app_prefs"
    private val KEY_REGISTRADO = "usuario_registrado"

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_splash, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // Esperamos un segundo (o el tiempo que quieras de animación/splash)
        Handler(Looper.getMainLooper()).postDelayed({

            // 1) Recuperamos SharedPreferences en modo privado
            val prefs = requireActivity()
                .getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

            // 2) Revisamos si existe la clave “usuario_registrado”
            //    (por ejemplo, se puso a true tras completar el registro/login)
            val registrado = prefs.getBoolean(KEY_REGISTRADO, false)

            if (registrado) {
                // Usuario ya está registrado: vamos a “Mis Rutinas”
                findNavController().navigate(R.id.action_splash_to_rutinasFragment)
            } else {
                // Usuario NO registrado (o es primera vez): vamos al registro
                findNavController().navigate(R.id.action_splash_to_register)
            }

        }, 1000) // 1000 ms = 1 segundo de retraso
    }
}
