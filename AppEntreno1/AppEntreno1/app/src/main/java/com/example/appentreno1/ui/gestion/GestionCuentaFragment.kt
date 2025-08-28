// app/src/main/java/com/example/appentreno1/ui/gestion/GestionCuentaFragment.kt
package com.example.appentreno1.ui.gestion

import android.os.Bundle
import android.text.TextUtils
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.Observer
import androidx.navigation.fragment.findNavController
import com.example.appentreno1.R
import com.example.appentreno1.data.local.entity.UsuarioEntity
import com.example.appentreno1.ui.viewmodel.GestionCuentaViewModel
import com.google.android.material.button.MaterialButton
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class GestionCuentaFragment : Fragment() {

    private val vm: GestionCuentaViewModel by viewModels()

    private lateinit var etPeso: EditText
    private lateinit var etAltura: EditText
    private lateinit var spinnerSexo: Spinner
    private lateinit var spinnerActividad: Spinner
    private lateinit var spinnerObjetivo: Spinner
    private lateinit var btnGuardar: MaterialButton
    private lateinit var btnCancelar: MaterialButton
    private lateinit var tvFeedback: TextView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_gestion_cuenta, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // 1) Referenciamos vistas EXACTAMENTE por los IDs del XML
        etPeso = view.findViewById(R.id.etPesoUsuario)
        etAltura = view.findViewById(R.id.etAlturaUsuario)
        spinnerSexo = view.findViewById(R.id.spinnerSexoUsuario)
        spinnerActividad = view.findViewById(R.id.spinnerActividadUsuario)
        spinnerObjetivo = view.findViewById(R.id.spinnerObjetivoUsuario)
        btnGuardar = view.findViewById(R.id.btnGuardarUsuario)
        btnCancelar = view.findViewById(R.id.btnCancelarUsuario)
        tvFeedback = view.findViewById(R.id.tvFeedbackUsuario)

        // 2) Poblar los Spinners con los arrays definidos en res/values/arrays.xml
        ArrayAdapter.createFromResource(
            requireContext(),
            R.array.array_sexo,            // ["Hombre","Mujer"]
            android.R.layout.simple_spinner_item
        ).also { adapter ->
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            spinnerSexo.adapter = adapter
        }

        ArrayAdapter.createFromResource(
            requireContext(),
            R.array.array_nivel_actividad, // ["Sedentario","Ligero","Moderado","Activo","Muy Activo"]
            android.R.layout.simple_spinner_item
        ).also { adapter ->
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            spinnerActividad.adapter = adapter
        }

        ArrayAdapter.createFromResource(
            requireContext(),
            R.array.array_objetivo,        // ["Mantener","Perder","Ganar"]
            android.R.layout.simple_spinner_item
        ).also { adapter ->
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            spinnerObjetivo.adapter = adapter
        }

        // 3) Observar el LiveData<UsuarioEntity?> desde el ViewModel y precargar campos
        vm.usuarioLive.observe(viewLifecycleOwner, Observer { usuario ->
            if (usuario != null) {
                etPeso.setText(usuario.peso.toString())
                etAltura.setText(usuario.altura.toString())

                // Sexo: "H"->posición 0, "M"->posición 1
                val posSexo = if (usuario.sexo == "H") 0 else 1
                spinnerSexo.setSelection(posSexo)

                // Nivel de actividad: ya guardamos el índice en la BD
                spinnerActividad.setSelection(usuario.nivelActividadIndex)

                // Objetivo: mapeo a índices 0="mantener", 1="perder", 2="ganar"
                val objetivoIndex = when (usuario.objetivoCalorico.lowercase()) {
                    "mantener" -> 0
                    "perder"   -> 1
                    "ganar"    -> 2
                    else       -> 0
                }
                spinnerObjetivo.setSelection(objetivoIndex)
            }
        })

        // 4) Configurar el botón “Guardar” para crear un UsuarioEntity y mandarlo al ViewModel
        btnGuardar.setOnClickListener {
            val pesoStr = etPeso.text.toString().trim()
            val alturaStr = etAltura.text.toString().trim()
            if (TextUtils.isEmpty(pesoStr) || TextUtils.isEmpty(alturaStr)) {
                Toast.makeText(requireContext(), "Peso y altura obligatorios", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            val peso = pesoStr.toDoubleOrNull()
            val altura = alturaStr.toIntOrNull()
            if (peso == null || altura == null) {
                Toast.makeText(requireContext(), "Valores inválidos", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            // Sexo (“H”=0, “M”=1)
            val sexo = if (spinnerSexo.selectedItemPosition == 0) "H" else "M"
            // Nivel de actividad: guardamos el índice
            val nivelIndex = spinnerActividad.selectedItemPosition
            // Objetivo calórico: 0->“mantener”, 1->“perder”, 2->“ganar”
            val objetivoStr = when (spinnerObjetivo.selectedItemPosition) {
                0 -> "mantener"
                1 -> "perder"
                2 -> "ganar"
                else -> "mantener"
            }

            // Crear UsuarioEntity con id fijo 1
            val usuarioNuevo = UsuarioEntity(
                id = 1,
                peso = peso,
                altura = altura,
                sexo = sexo,
                nivelActividadIndex = nivelIndex,
                objetivoCalorico = objetivoStr
            )
            vm.guardarUsuario(usuarioNuevo)
        }

        // 5) Botón “Cancelar” vuelve atrás
        btnCancelar.setOnClickListener {
            findNavController().popBackStack()
        }

        // 6) Observar mensaje de feedback y mostrarlo en tvFeedbackUsuario
        vm.mensaje.observe(viewLifecycleOwner, Observer { msg ->
            if (!msg.isNullOrEmpty()) {
                tvFeedback.text = msg
                tvFeedback.visibility = View.VISIBLE
                vm.limpiarMensaje()
            }
        })
    }
}
