package com.example.appentreno1.data.remote

import com.example.appentreno1.data.api.NutritionRequest
import com.example.appentreno1.data.api.NutritionResponse
import com.example.appentreno1.data.api.RecognitionResponse
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Header
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part
import retrofit2.http.Path

interface LogMealApiService {

    // Para reconocimiento de imagen (detectar platillo)
    @Multipart
    @POST("image/recognition/complete/{model_version}")
    suspend fun recognizeDish(
        @Header("Authorization")
        authHeader: String,

        @Path("model_version")
        modelVersion: String,

        @Part
        image: MultipartBody.Part
    ): Response<RecognitionResponse>


    // Para obtener info nutricional (nutritionalInfo) de un plato detectado
    @POST("nutrition/recipe/nutritionalInfo/{model_version}")
    suspend fun fetchNutrition(
        @Header("Authorization")
        authHeader: String,

        @Path("model_version")
        modelVersion: String,

        @Body
        nutritionRequest: NutritionRequest
    ): Response<NutritionResponse>
}
