// app/src/main/java/com/example/appentreno1/ui/nutricion/NutricionFragment.kt
package com.example.appentreno1.ui.nutricion

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.provider.MediaStore
import android.util.Log
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.example.appentreno1.R
import com.example.appentreno1.data.api.NutritionRequest
import com.example.appentreno1.data.local.entity.ComidaEntity
import com.example.appentreno1.data.repository.ComidaRepository
import com.example.appentreno1.ui.viewmodel.NutricionViewModel
import com.google.android.material.progressindicator.CircularProgressIndicator
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.launch
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.text.SimpleDateFormat
import java.util.*
import javax.inject.Inject

@AndroidEntryPoint
class NutricionFragment : Fragment() {

    companion object {
        private const val MODEL_VERSION = "v1.0"
        private const val AUTH_TOKEN = "Bearer cdf21e1f7720176487c45b1683200014e1c59fa1"

        // Claves para guardar en Bundle el estado de los anillos y la ruta de la foto
        private const val BUNDLE_KEY_PHOTO_PATH         = "currentPhotoPath"
        private const val BUNDLE_KEY_CAL_MAX            = "bundleCalMax"
        private const val BUNDLE_KEY_CAL_PROGRESS       = "bundleCalProgress"
        private const val BUNDLE_KEY_PROT_MAX           = "bundleProtMax"
        private const val BUNDLE_KEY_PROT_PROGRESS      = "bundleProtProgress"
        private const val BUNDLE_KEY_FAT_MAX            = "bundleFatMax"
        private const val BUNDLE_KEY_FAT_PROGRESS       = "bundleFatProgress"
        private const val BUNDLE_KEY_CARB_MAX           = "bundleCarbMax"
        private const val BUNDLE_KEY_CARB_PROGRESS      = "bundleCarbProgress"
    }

    // --- Views ---
    private lateinit var cpiCalorias: CircularProgressIndicator
    private lateinit var tvCaloriasCenter: TextView
    private lateinit var cpiProteinas: CircularProgressIndicator
    private lateinit var tvProteinasCenter: TextView
    private lateinit var cpiGrasas: CircularProgressIndicator
    private lateinit var tvGrasasCenter: TextView
    private lateinit var cpiHidratos: CircularProgressIndicator
    private lateinit var tvHidratosCenter: TextView
    private lateinit var btnTomarFoto: View
    private lateinit var rvComidasHoy: RecyclerView

    // Ruta de la foto actual (se guarda/restaura en Bundle para rotación)
    private var currentPhotoPath: String? = null

    // Inyectamos el repositorio y el ViewModel
    @Inject
    lateinit var comidaRepo: ComidaRepository
    private val vm: NutricionViewModel by viewModels()

    // --- Variables para guardar/restaurar el estado de los anillos ---
    private var savedCalMax: Int = 0
    private var savedCalProgress: Int = 0
    private var savedProtMax: Int = 0
    private var savedProtProgress: Int = 0
    private var savedFatMax: Int = 0
    private var savedFatProgress: Int = 0
    private var savedCarbMax: Int = 0
    private var savedCarbProgress: Int = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        // Restauramos currentPhotoPath y estado de los anillos si existe
        savedInstanceState?.let { bundle ->
            currentPhotoPath = bundle.getString(BUNDLE_KEY_PHOTO_PATH)

            savedCalMax = bundle.getInt(BUNDLE_KEY_CAL_MAX, 0)
            savedCalProgress = bundle.getInt(BUNDLE_KEY_CAL_PROGRESS, 0)
            savedProtMax = bundle.getInt(BUNDLE_KEY_PROT_MAX, 0)
            savedProtProgress = bundle.getInt(BUNDLE_KEY_PROT_PROGRESS, 0)
            savedFatMax = bundle.getInt(BUNDLE_KEY_FAT_MAX, 0)
            savedFatProgress = bundle.getInt(BUNDLE_KEY_FAT_PROGRESS, 0)
            savedCarbMax = bundle.getInt(BUNDLE_KEY_CARB_MAX, 0)
            savedCarbProgress = bundle.getInt(BUNDLE_KEY_CARB_PROGRESS, 0)
        }
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        // Guardamos la ruta de la foto
        currentPhotoPath?.let {
            outState.putString(BUNDLE_KEY_PHOTO_PATH, it)
        }
        // Guardamos el estado de cada anillo (max y progreso)
        outState.putInt(BUNDLE_KEY_CAL_MAX, cpiCalorias.max)
        outState.putInt(BUNDLE_KEY_CAL_PROGRESS, cpiCalorias.progress)
        outState.putInt(BUNDLE_KEY_PROT_MAX, cpiProteinas.max)
        outState.putInt(BUNDLE_KEY_PROT_PROGRESS, cpiProteinas.progress)
        outState.putInt(BUNDLE_KEY_FAT_MAX, cpiGrasas.max)
        outState.putInt(BUNDLE_KEY_FAT_PROGRESS, cpiGrasas.progress)
        outState.putInt(BUNDLE_KEY_CARB_MAX, cpiHidratos.max)
        outState.putInt(BUNDLE_KEY_CARB_PROGRESS, cpiHidratos.progress)
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_nutricion, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        // — Inicializamos Views —
        cpiCalorias = view.findViewById(R.id.cpiCalorias)
        tvCaloriasCenter = view.findViewById(R.id.tvCaloriasCenter)
        cpiProteinas = view.findViewById(R.id.cpiProteinas)
        tvProteinasCenter = view.findViewById(R.id.tvProteinasCenter)
        cpiGrasas = view.findViewById(R.id.cpiGrasas)
        tvGrasasCenter = view.findViewById(R.id.tvGrasasCenter)
        cpiHidratos = view.findViewById(R.id.cpiHidratos)
        tvHidratosCenter = view.findViewById(R.id.tvHidratosCenter)
        btnTomarFoto = view.findViewById(R.id.btnTomarFoto)
        rvComidasHoy = view.findViewById(R.id.rvComidasHoy)

        // Si guardamos valores previos de “max” y “progress”, los aplicamos inmediatamente
        if (savedCalMax > 0 || savedCalProgress > 0) {
            cpiCalorias.max = savedCalMax
            cpiCalorias.progress = savedCalProgress
            tvCaloriasCenter.text = "$savedCalProgress/${savedCalMax} kcal"
        }
        if (savedProtMax > 0 || savedProtProgress > 0) {
            cpiProteinas.max = savedProtMax
            cpiProteinas.progress = savedProtProgress
            tvProteinasCenter.text = "$savedProtProgress/${savedProtMax} g"
        }
        if (savedFatMax > 0 || savedFatProgress > 0) {
            cpiGrasas.max = savedFatMax
            cpiGrasas.progress = savedFatProgress
            tvGrasasCenter.text = "$savedFatProgress/${savedFatMax} g"
        }
        if (savedCarbMax > 0 || savedCarbProgress > 0) {
            cpiHidratos.max = savedCarbMax
            cpiHidratos.progress = savedCarbProgress
            tvHidratosCenter.text = "$savedCarbProgress/${savedCarbMax} g"
        }

        // — Configuramos RecyclerView + Adapter —
        rvComidasHoy.layoutManager = LinearLayoutManager(requireContext())
        val adapter = ComidasHoyAdapter { comida ->
            vm.deleteComidaLocal(comida)
        }
        rvComidasHoy.adapter = adapter

        // — Observamos Flows / LiveData —

        // 1) Lista de comidas de hoy
        vm.comidasHoyLive.observe(viewLifecycleOwner) { lista ->
            adapter.submitList(lista)
            // Recalculamos anillos con la lista actualizada
            updateAnillosProgreso(lista)
        }

        // 2) Metas del usuario: cada vez que cambie, asignamos “max” a cada indicador
        vm.objetivoCaloriasLive.observe(viewLifecycleOwner) { targetCal ->
            cpiCalorias.max = targetCal
            // Si buscamos mantener el progreso anterior, no sobreescribimos “progress” aquí:
            // en cambio, se recalcula en updateAnillosProgreso.
        }
        vm.objetivoProtLive.observe(viewLifecycleOwner) { targetProt ->
            cpiProteinas.max = targetProt
        }
        vm.objetivoFatLive.observe(viewLifecycleOwner) { targetFat ->
            cpiGrasas.max = targetFat
        }
        vm.objetivoCarbLive.observe(viewLifecycleOwner) { targetCarb ->
            cpiHidratos.max = targetCarb
        }

        // — Botón de cámara —
        btnTomarFoto.setOnClickListener { checkCameraPermissionAndOpenCamera() }
    }

    // Recalcula y actualiza “progress” en cada anillo según la lista de comidas
    private fun updateAnillosProgreso(lista: List<ComidaEntity>) {
        var sumaCal = 0.0
        var sumaProt = 0.0
        var sumaFat = 0.0
        var sumaCarb = 0.0

        lista.forEach {
            sumaCal += it.calories
            sumaProt += it.protein
            sumaFat += it.fat
            sumaCarb += it.carbohydrates
        }

        updateCaloriasProgress(sumaCal)
        updateProteinasProgress(sumaProt)
        updateGrasasProgress(sumaFat)
        updateHidratosProgress(sumaCarb)
    }

    private fun updateCaloriasProgress(total: Double) {
        val maxVal = cpiCalorias.max.toDouble()
        val progreso = total.coerceAtMost(maxVal).toInt()
        cpiCalorias.progress = progreso
        tvCaloriasCenter.text = "${progreso}/${maxVal.toInt()} kcal"
    }

    private fun updateProteinasProgress(total: Double) {
        val maxVal = cpiProteinas.max.toDouble()
        val progreso = total.coerceAtMost(maxVal).toInt()
        cpiProteinas.progress = progreso
        tvProteinasCenter.text = "${progreso}/${maxVal.toInt()} g"
    }

    private fun updateGrasasProgress(total: Double) {
        val maxVal = cpiGrasas.max.toDouble()
        val progreso = total.coerceAtMost(maxVal).toInt()
        cpiGrasas.progress = progreso
        tvGrasasCenter.text = "${progreso}/${maxVal.toInt()} g"
    }

    private fun updateHidratosProgress(total: Double) {
        val maxVal = cpiHidratos.max.toDouble()
        val progreso = total.coerceAtMost(maxVal).toInt()
        cpiHidratos.progress = progreso
        tvHidratosCenter.text = "${progreso}/${maxVal.toInt()} g"
    }

    // ----------------------------
    // Cámara: permiso + abrir cámara
    // ----------------------------
    private fun checkCameraPermissionAndOpenCamera() {
        if (ContextCompat.checkSelfPermission(
                requireContext(),
                Manifest.permission.CAMERA
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            requestPermissionLauncher.launch(Manifest.permission.CAMERA)
        } else {
            dispatchTakePictureIntent()
        }
    }

    private val requestPermissionLauncher =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
            if (granted) {
                dispatchTakePictureIntent()
            } else {
                Toast.makeText(requireContext(), "Se necesita permiso de cámara", Toast.LENGTH_SHORT).show()
            }
        }

    private fun dispatchTakePictureIntent() {
        val takePictureIntent = Intent(MediaStore.ACTION_IMAGE_CAPTURE)
        takePictureIntent.resolveActivity(requireActivity().packageManager)?.let {
            val photoFile: File? = try {
                createImageFile()
            } catch (ex: IOException) {
                Log.e("NutricionFrag", "Error creando archivo: ${ex.message}")
                null
            }
            photoFile?.also {
                currentPhotoPath = it.absolutePath
                val photoURI: Uri = FileProvider.getUriForFile(
                    requireContext(),
                    "${requireContext().packageName}.fileprovider",
                    it
                )
                takePictureIntent.putExtra(MediaStore.EXTRA_OUTPUT, photoURI)
                cameraLauncher.launch(takePictureIntent)
            }
        }
    }

    private val cameraLauncher =
        registerForActivityResult(ActivityResultContracts.StartActivityForResult()) { result ->
            if (result.resultCode == android.app.Activity.RESULT_OK) {
                if (!currentPhotoPath.isNullOrEmpty()) {
                    processCapturedPhoto()
                } else {
                    Toast.makeText(requireContext(), "Error: no se encontró la ruta de la foto", Toast.LENGTH_SHORT).show()
                }
            } else {
                Toast.makeText(requireContext(), "Foto cancelada", Toast.LENGTH_SHORT).show()
            }
        }

    @Throws(IOException::class)
    private fun createImageFile(): File {
        val timeStamp: String = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val storageDir: File = requireContext().cacheDir
        return File.createTempFile(
            "JPEG_${timeStamp}_",
            ".jpg",
            storageDir
        )
    }

    // --------------------------------
    // Procesar foto y llamar a LogMeal
    // --------------------------------
    private fun processCapturedPhoto() {
        val originalFile = File(currentPhotoPath!!)
        if (!originalFile.exists()) {
            Toast.makeText(requireContext(), "No se encontró la foto", Toast.LENGTH_SHORT).show()
            return
        }

        lifecycleScope.launch {
            try {
                // Comprimir la imagen
                val compressedFile = createCompressedJpeg(originalFile.absolutePath)

                // Crear MultipartBody
                val requestFile = withContext(Dispatchers.IO) {
                    compressedFile.asRequestBody("image/jpeg".toMediaTypeOrNull())
                }
                val body = MultipartBody.Part.createFormData(
                    "image", compressedFile.name, requestFile
                )

                // 1) recognizeDish
                val recognitionResponse = comidaRepo.recognizeDish(
                    authHeader = AUTH_TOKEN,
                    modelVersion = MODEL_VERSION,
                    image = body
                )

                // 2) Extraer dishName e imageId
                val imageIdLong = recognitionResponse.imageId.toLong()
                val firstResult = recognitionResponse.recognition_results.firstOrNull()
                if (firstResult == null) {
                    Toast.makeText(requireContext(), "No se reconoció ningún plato", Toast.LENGTH_SHORT).show()
                    compressedFile.delete()
                    return@launch
                }
                val dishName = firstResult.name

                // 3) Preparar NutritionRequest
                val nutritionRequest = NutritionRequest(
                    dishName = dishName,
                    imageId = imageIdLong,
                    dishId = null
                )

                // 4) fetchRecipeNutrition
                val nutritionResponse = comidaRepo.fetchRecipeNutrition(
                    authHeader = AUTH_TOKEN,
                    modelVersion = MODEL_VERSION,
                    nutritionRequest = nutritionRequest
                )

                // 5) Extraer macros
                val freeInfo = nutritionResponse.nutritionalInfo
                val factor = 1.0
                val caloriasPorcion = freeInfo.calories * factor
                val carboPorcion = freeInfo.totalNutrients["CHOCDF"]?.quantity?.times(factor) ?: 0.0
                val protPorcion = freeInfo.totalNutrients["PROCNT"]?.quantity?.times(factor) ?: 0.0
                val fatPorcion = freeInfo.totalNutrients["FAT"]?.quantity?.times(factor) ?: 0.0

                // 6) Insertar en BD local con photoPath = compressedFile.absolutePath
                val nuevaComida = ComidaEntity(
                    dishName = dishName,
                    calories = caloriasPorcion,
                    carbohydrates = carboPorcion,
                    protein = protPorcion,
                    fat = fatPorcion,
                    timestamp = System.currentTimeMillis(),
                    photoPath = compressedFile.absolutePath
                )
                comidaRepo.insertComidaLocal(nuevaComida)
                Toast.makeText(requireContext(), "Comida agregada: $dishName", Toast.LENGTH_SHORT).show()

                // NOTA: No borramos compressedFile para que la miniatura permanezca disponible.

            } catch (e: Exception) {
                Log.e("NutricionFrag", "Error en LogMeal API", e)
                Toast.makeText(requireContext(), "Error en LogMeal API", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private suspend fun createCompressedJpeg(originalPath: String): File =
        withContext(Dispatchers.IO) {
            val options = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            BitmapFactory.decodeFile(originalPath, options)
            val origWidth = options.outWidth
            val origHeight = options.outHeight

            val maxDimension = 800
            var inSample = 1
            while (origWidth / inSample > maxDimension || origHeight / inSample > maxDimension) {
                inSample *= 2
            }

            val decodeOpts = BitmapFactory.Options().apply {
                inSampleSize = inSample
                inPreferredConfig = Bitmap.Config.RGB_565
            }
            val bitmap = BitmapFactory.decodeFile(originalPath, decodeOpts)
                ?: throw IOException("No se pudo decodificar la imagen")

            val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
            val tempFile = File(requireContext().cacheDir, "CMP_${timeStamp}.jpg")
            val fos = FileOutputStream(tempFile)

            bitmap.compress(Bitmap.CompressFormat.JPEG, 60, fos)
            fos.flush()
            fos.close()
            bitmap.recycle()

            return@withContext tempFile
        }
}
