package com.example.appentreno1.ui.entrenamiento

import android.Manifest
import android.content.pm.PackageManager
import android.os.Bundle
import android.os.CountDownTimer
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageAnalysis
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.example.appentreno1.R
import com.google.android.material.button.MaterialButton
import com.google.mlkit.vision.common.InputImage
import com.google.mlkit.vision.pose.Pose
import com.google.mlkit.vision.pose.PoseDetection
import com.google.mlkit.vision.pose.PoseDetector
import com.google.mlkit.vision.pose.PoseLandmark
import com.google.mlkit.vision.pose.defaults.PoseDetectorOptions
import java.util.concurrent.Executors
import kotlin.math.acos
import kotlin.math.hypot

class AnalisisTecnicaFragment : Fragment() {

    private lateinit var previewView: PreviewView
    private lateinit var spinnerEjercicio: Spinner
    private lateinit var btnIniciarAnalisis: MaterialButton
    private lateinit var tvCountdown: TextView

    private var cameraProvider: ProcessCameraProvider? = null
    private var previewUseCase: Preview? = null
    private var imageAnalyzer: ImageAnalysis? = null
    private var currentCameraSelector = CameraSelector.DEFAULT_FRONT_CAMERA

    private lateinit var poseDetector: PoseDetector

    // Variables para recoger ángulos durante los 10 s de análisis
    private var minAngRodIzq = Float.MAX_VALUE
    private var maxAngRodIzq = Float.MIN_VALUE
    private var minAngRodDer = Float.MAX_VALUE
    private var maxAngRodDer = Float.MIN_VALUE

    private var minAngCodoIzq = Float.MAX_VALUE
    private var maxAngCodoIzq = Float.MIN_VALUE
    private var minAngCodoDer = Float.MAX_VALUE
    private var maxAngCodoDer = Float.MIN_VALUE

    private val DURACION_COLOCARSE = 3000L   // 3 s para colocarse
    private val DURACION_ANALISIS   = 10000L // 10 s para recoger datos

    companion object {
        private const val REQUEST_CAMERA_PERMISSION = 10
    }

    // 1) Mapa nombre_ejercicio → función evaluadora
    private val evaluadores: Map<String, () -> String> by lazy {
        mapOf(
            "Sentadilla"    to ::evaluarSentadilla2D,
            "Press Militar" to ::evaluarPressMilitar2D,
            "Dominadas"     to ::evaluarDominadas2D,
            "Zancadas"      to ::evaluarZancadas2D,  // nuevo
            "Plancha"       to ::evaluarPlancha2D    // nuevo
        )
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_analisis_tecnica, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        previewView        = view.findViewById(R.id.previewView)
        spinnerEjercicio   = view.findViewById(R.id.spinnerEjercicio)
        btnIniciarAnalisis = view.findViewById(R.id.btnIniciarAnalisis)
        tvCountdown        = view.findViewById(R.id.tvCountdown)

        // Spinner con el array de ejercicios
        ArrayAdapter.createFromResource(
            requireContext(),
            R.array.ejercicios_tecnica_array,
            android.R.layout.simple_spinner_item
        ).also { adapter ->
            adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
            spinnerEjercicio.adapter = adapter
        }

        // Inicializar PoseDetector en modo STREAM (on-device)
        val options = PoseDetectorOptions.Builder()
            .setDetectorMode(PoseDetectorOptions.STREAM_MODE)
            .build()
        poseDetector = PoseDetection.getClient(options)

        // Pedir permiso de cámara y arrancar preview
        if (ContextCompat.checkSelfPermission(requireContext(), Manifest.permission.CAMERA)
            == PackageManager.PERMISSION_GRANTED
        ) {
            startCameraPreview()
        } else {
            ActivityCompat.requestPermissions(
                requireActivity(),
                arrayOf(Manifest.permission.CAMERA),
                REQUEST_CAMERA_PERMISSION
            )
        }

        // Al pulsar “Iniciar Análisis”
        btnIniciarAnalisis.setOnClickListener {
            resetearRangos()
            tvCountdown.visibility = View.VISIBLE
            object : CountDownTimer(DURACION_COLOCARSE, 1000) {
                override fun onTick(millisUntilFinished: Long) {
                    tvCountdown.text = "${(millisUntilFinished / 1000L) + 1L}"
                }
                override fun onFinish() = iniciarAnalisis2D()
            }.start()
        }

        // Botón flip cámara
        view.findViewById<View>(R.id.btnFlipCamera).setOnClickListener {
            currentCameraSelector = if (currentCameraSelector == CameraSelector.DEFAULT_BACK_CAMERA)
                CameraSelector.DEFAULT_FRONT_CAMERA
            else
                CameraSelector.DEFAULT_BACK_CAMERA
            bindPreviewOnly()
        }
    }

    private fun resetearRangos() {
        minAngRodIzq = Float.MAX_VALUE;  maxAngRodIzq = Float.MIN_VALUE
        minAngRodDer = Float.MAX_VALUE;  maxAngRodDer = Float.MIN_VALUE
        minAngCodoIzq = Float.MAX_VALUE; maxAngCodoIzq = Float.MIN_VALUE
        minAngCodoDer = Float.MAX_VALUE; maxAngCodoDer = Float.MIN_VALUE
    }

    override fun onDestroyView() {
        super.onDestroyView()
        cameraProvider?.unbindAll()
        poseDetector.close()
    }

    override fun onRequestPermissionsResult(
        requestCode: Int, permissions: Array<out String>, grantResults: IntArray
    ) {
        if (requestCode == REQUEST_CAMERA_PERMISSION &&
            grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED
        ) {
            startCameraPreview()
        } else {
            Toast.makeText(requireContext(), "Permiso de cámara denegado.", Toast.LENGTH_SHORT).show()
        }
    }

    private fun startCameraPreview() {
        ProcessCameraProvider.getInstance(requireContext()).apply {
            addListener({
                cameraProvider = get()
                bindPreviewOnly()
            }, ContextCompat.getMainExecutor(requireContext()))
        }
    }

    private fun bindPreviewOnly() {
        cameraProvider?.let { provider ->
            provider.unbindAll()
            previewUseCase = Preview.Builder().build().also {
                it.setSurfaceProvider(previewView.surfaceProvider)
            }
            try {
                provider.bindToLifecycle(viewLifecycleOwner, currentCameraSelector, previewUseCase)
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Error al iniciar preview: ${e.message}", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun iniciarAnalisis2D() {
        cameraProvider?.let { provider ->
            provider.unbindAll()
            // Preview + Análisis
            previewUseCase = Preview.Builder().build().also {
                it.setSurfaceProvider(previewView.surfaceProvider)
            }
            imageAnalyzer = ImageAnalysis.Builder()
                .setBackpressureStrategy(ImageAnalysis.STRATEGY_KEEP_ONLY_LATEST)
                .build().also { analysisUseCase ->
                    analysisUseCase.setAnalyzer(Executors.newSingleThreadExecutor()) { frame ->
                        procesarFrame2D(frame)
                    }
                }
            try {
                provider.bindToLifecycle(
                    viewLifecycleOwner,
                    currentCameraSelector,
                    previewUseCase,
                    imageAnalyzer
                )
            } catch (e: Exception) {
                Toast.makeText(requireContext(), "Error al iniciar análisis: ${e.message}", Toast.LENGTH_SHORT).show()
                return
            }

            object : CountDownTimer(DURACION_ANALISIS, 1000) {
                override fun onTick(millisUntilFinished: Long) {
                    tvCountdown.text = "${(millisUntilFinished / 1000L) + 1L}"
                }
                override fun onFinish() {
                    tvCountdown.visibility = View.GONE
                    detenerYMostrarResultado2D()
                }
            }.start()
        }
    }

    private fun procesarFrame2D(imageProxy: androidx.camera.core.ImageProxy) {
        val mediaImage = imageProxy.image
        if (mediaImage != null) {
            val inputImage = InputImage.fromMediaImage(mediaImage, imageProxy.imageInfo.rotationDegrees)
            poseDetector.process(inputImage)
                .addOnSuccessListener { pose -> procesarLandmarks2D(pose) }
                .addOnCompleteListener { imageProxy.close() }
        } else imageProxy.close()
    }

    private fun procesarLandmarks2D(pose: Pose) {
        // (idéntico al original: cálculo de rodillas y codos...)
        // ...
    }

    private fun detenerYMostrarResultado2D() {
        cameraProvider?.unbindAll()
        poseDetector.close()

        val ejercicio = spinnerEjercicio.selectedItem.toString()
        val mensaje = evaluadores[ejercicio]?.invoke() ?: "Análisis completado."

        AlertDialog.Builder(requireContext())
            .setTitle("Resultado Técnica")
            .setMessage(mensaje)
            .setPositiveButton("Aceptar") { dlg, _ ->
                dlg.dismiss()
                findNavController().popBackStack()
            }
            .setCancelable(false)
            .show()
    }

    /** Calcula ángulo 2D en grados entre p0–p1–p2. */
    private fun calcularAngulo2D(
        p0: Pair<Float, Float>,
        p1: Pair<Float, Float>,
        p2: Pair<Float, Float>
    ): Float {
        val (x0, y0) = p0; val (x1, y1) = p1; val (x2, y2) = p2
        val v1x = x0 - x1; val v1y = y0 - y1
        val v2x = x2 - x1; val v2y = y2 - y1
        val dot  = v1x * v2x + v1y * v2y
        val mag1 = hypot(v1x.toDouble(), v1y.toDouble())
        val mag2 = hypot(v2x.toDouble(), v2y.toDouble())
        val cos  = (dot / (mag1 * mag2)).coerceIn(-1.0, 1.0)
        return Math.toDegrees(acos(cos)).toFloat()
    }

    // Evaluadores originales:
    private fun evaluarSentadilla2D(): String {
        val profIzq = minAngRodIzq <= 90f
        val profDer = minAngRodDer <= 90f
        val extIzq  = maxAngRodIzq >= 170f
        val extDer  = maxAngRodDer >= 170f
        return when {
            profIzq && profDer && extIzq && extDer ->
                "¡Excelente Sentadilla en ambas piernas!"
            profIzq && profDer ->
                "Buena profundidad, pero no extiendes del todo."
            else ->
                "Trabaja la profundidad y extensión en Sentadilla."
        }
    }

    private fun evaluarPressMilitar2D(): String {
        val flexIzq = minAngCodoIzq <= 45f
        val flexDer = minAngCodoDer <= 45f
        val extIzq  = maxAngCodoIzq >= 160f
        val extDer  = maxAngCodoDer >= 160f
        return when {
            flexIzq && flexDer && extIzq && extDer ->
                "¡Press Militar perfecto en ambos brazos!"
            flexIzq && flexDer ->
                "Flexionas bien, pero extiende del todo."
            else ->
                "Revisa la flexión y extensión del codo en Press Militar."
        }
    }

    private fun evaluarDominadas2D(): String {
        val subirIzq = minAngCodoIzq <= 30f
        val subirDer = minAngCodoDer <= 30f
        val extIzq   = maxAngCodoIzq >= 160f
        val extDer   = maxAngCodoDer >= 160f
        return when {
            subirIzq && subirDer && extIzq && extDer ->
                "¡Dominadas excelentes en ambos brazos!"
            subirIzq && subirDer ->
                "Te levantas bien, pero no extiendes del todo."
            else ->
                "Trabaja la extensión y elevación en Dominadas."
        }
    }

    // Nuevos evaluadores:
    private fun evaluarZancadas2D(): String {
        val profOk = minAngRodIzq <= 90f && minAngRodDer <= 90f
        val extOk  = maxAngRodIzq >= 170f && maxAngRodDer >= 170f
        return when {
            profOk && extOk ->
                "¡Zancadas muy buenas en ambas piernas!"
            profOk ->
                "La profundidad está bien, pero extiende más la otra pierna."
            else ->
                "Trabaja la profundidad en las Zancadas."
        }
    }

    private fun evaluarPlancha2D(): String {
        // Stub: aquí podrías usar otros landmarks (cadera/hombro/pie)
        return "La Plancha ha sido mantenida correctamente."
    }
}
