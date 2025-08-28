package com.example.appentreno1.data.remote

import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part

/**
 * Interfaz para llamar a la API de LogMeal (análisis de imágenes de comida).
 * Asegúrate de haber añadido en build.gradle las dependencias de Retrofit y OkHttp:
 *
 * implementation "com.squareup.retrofit2:retrofit:2.x.x"
 * implementation "com.squareup.retrofit2:converter-gson:2.x.x"
 * implementation "com.squareup.okhttp3:logging-interceptor:4.x.x"
 *
 * Reemplaza las rutas y parámetros según la documentación oficial de LogMeal.
 */
interface LogMealService {

    @Multipart
    @POST("v2/image/upload")  // Ajusta la ruta a la que LogMeal exponga en su API
    suspend fun uploadImage(
        @Part image: MultipartBody.Part,
        @Part("detection_flags") detectionFlags: RequestBody,
        @Part("library") library: RequestBody,
        @Part("multiple_of") multipleOf: RequestBody
    ): Response<LogMealResponse>
}
