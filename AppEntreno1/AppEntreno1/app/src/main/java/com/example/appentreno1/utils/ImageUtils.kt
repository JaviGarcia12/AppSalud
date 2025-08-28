package com.example.appentreno1.utils

import android.content.Context
import android.net.Uri
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody
import java.io.InputStream

object ImageUtils {

    fun crearMultipartDeUri(
        context: Context,
        uriImagen: Uri,
        nombreCampo: String = "image"
    ): MultipartBody.Part? {
        val inputStream: InputStream? = context.contentResolver.openInputStream(uriImagen)
        val tempFile = kotlin.io.path.createTempFile(suffix = ".jpg").toFile()
        inputStream?.use { input ->
            tempFile.outputStream().use { output ->
                input.copyTo(output)
            }
        }
        val requestFile = MultipartBody.Part.createFormData(
            nombreCampo,
            tempFile.name,
            RequestBody.create("image/jpeg".toMediaTypeOrNull(), tempFile)
        )
        return requestFile
    }
}
