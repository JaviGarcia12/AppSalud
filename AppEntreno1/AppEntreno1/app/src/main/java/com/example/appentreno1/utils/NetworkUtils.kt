package com.example.appentreno1.utils

import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import java.io.File

object NetworkUtils {

    fun crearPartImagen(nombreCampo: String, rutaArchivo: String): MultipartBody.Part {
        val file = File(rutaArchivo)
        val requestFile = MultipartBody.Part.createFormData(
            nombreCampo,
            file.name,
            RequestBody.create("image/jpeg".toMediaTypeOrNull(), file)
        )
        return requestFile
    }
}
