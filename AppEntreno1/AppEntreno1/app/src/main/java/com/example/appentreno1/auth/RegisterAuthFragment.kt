// app/src/main/java/com/example/appentreno1/auth/RegisterAuthFragment.kt
package com.example.appentreno1.auth

import android.content.Context
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.Toast
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.appentreno1.R
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText

class RegisterAuthFragment : Fragment() {

    private val PREFS_NAME = "app_prefs"
    private val KEY_REGISTRADO = "usuario_registrado"

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_register_auth, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 1) Referencias a los campos en el layout:
        val etEmail    = view.findViewById<TextInputEditText>(R.id.etCorreo)
        val etPassword = view.findViewById<TextInputEditText>(R.id.etContrasena)
        val etNombre   = view.findViewById<TextInputEditText>(R.id.etNombre)
        val etEdad     = view.findViewById<TextInputEditText>(R.id.etEdad)
        val etSexo     = view.findViewById<TextInputEditText>(R.id.etSexo)
        val etAltura   = view.findViewById<TextInputEditText>(R.id.etAltura)
        val etPeso     = view.findViewById<TextInputEditText>(R.id.etPeso)

        // 2) Ahora “Objetivo” es un Spinner, no un TextInputEditText:
        val spinnerObjetivo = view.findViewById<Spinner>(R.id.spinnerObjetivo).apply {
            // Asignamos el array definido en res/values/strings.xml
            adapter = ArrayAdapter.createFromResource(
                requireContext(),
                R.array.objetivos_array,
                android.R.layout.simple_spinner_item
            ).also { adapterSpinner ->
                adapterSpinner.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            }
        }

        val btnRegistrar = view.findViewById<MaterialButton>(R.id.btnRegistrarAuth)

        btnRegistrar.setOnClickListener {
            // 3) Leemos todos los valores ingresados:
            val email    = etEmail.text?.toString()?.trim().orEmpty()
            val password = etPassword.text?.toString()?.trim().orEmpty()
            val nombre   = etNombre.text?.toString()?.trim().orEmpty()
            val edadStr  = etEdad.text?.toString()?.trim().orEmpty()
            val sexo     = etSexo.text?.toString()?.trim().orEmpty()
            val alturaStr= etAltura.text?.toString()?.trim().orEmpty()
            val pesoStr  = etPeso.text?.toString()?.trim().orEmpty()
            val objetivo = spinnerObjetivo.selectedItem.toString()

            // 4) Validación básica de que ningún campo esté vacío:
            if (email.isEmpty() ||
                password.isEmpty() ||
                nombre.isEmpty() ||
                edadStr.isEmpty() ||
                sexo.isEmpty() ||
                alturaStr.isEmpty() ||
                pesoStr.isEmpty() ||
                objetivo.isEmpty()
            ) {
                Toast.makeText(
                    requireContext(),
                    "Por favor, completa todos los campos.",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            // 5) Guardamos en SharedPreferences que ya se registró el usuario:
            val prefs = requireActivity()
                .getSharedPreferences("app_prefs", Context.MODE_PRIVATE)
            prefs.edit().putBoolean("usuario_registrado", true).apply()

// Luego navegas a Mis Rutinas:
            findNavController().navigate(R.id.action_registerAuth_to_rutinasFragment)

        }
    }
}
