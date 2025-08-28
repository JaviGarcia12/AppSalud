package com.example.appentreno1.data.repository

import com.example.appentreno1.data.api.NutritionRequest
import com.example.appentreno1.data.api.NutritionResponse
import com.example.appentreno1.data.api.RecognitionResponse
import com.example.appentreno1.data.local.dao.ComidaDao
import com.example.appentreno1.data.local.entity.ComidaEntity
import com.example.appentreno1.data.remote.LogMealApiService
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext
import okhttp3.MultipartBody
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ComidaRepository @Inject constructor(
    private val api: LogMealApiService, // Aquí se inyecta la API
    private val comidaDao: ComidaDao
) {

    // 1) Llamar a LogMeal v2 para reconocer el plato a partir de la imagen.
    suspend fun recognizeDish(
        authHeader: String,
        modelVersion: String,
        image: MultipartBody.Part
    ): RecognitionResponse = withContext(Dispatchers.IO) {
        val response = api.recognizeDish(authHeader, modelVersion, image)
        if (response.isSuccessful) {
            response.body() ?: throw Exception("RecognitionResponse.body() es nulo")
        } else {
            throw Exception("Error recognizeDish: ${response.code()} – ${response.message()}")
        }
    }

    // 2) Llamar a LogMeal v2 para obtener info nutricional del plato.
    suspend fun fetchRecipeNutrition(
        authHeader: String,
        modelVersion: String,
        nutritionRequest: NutritionRequest
    ): NutritionResponse = withContext(Dispatchers.IO) {
        val response = api.fetchNutrition(authHeader, modelVersion, nutritionRequest)
        if (response.isSuccessful) {
            response.body() ?: throw Exception("NutritionResponse.body() es nulo")
        } else {
            throw Exception("Error fetchRecipeNutrition: ${response.code()} – ${response.message()}")
        }
    }

    // 3) Insertar una comida en la base local (Room).
    suspend fun insertComidaLocal(comida: ComidaEntity): Long = withContext(Dispatchers.IO) {
        comidaDao.insertComida(comida)
    }

    // 4) Obtener Flow<List<ComidaEntity>> de las comidas entre dos timestamps.
    fun getComidasHoy(inicioDelDia: Long, finDelDia: Long): Flow<List<ComidaEntity>> =
        comidaDao.getComidasEntreTimestamps(inicioDelDia, finDelDia)

    // 5) Borrar una comida local de la BD.
    suspend fun deleteComidaLocal(comida: ComidaEntity) = withContext(Dispatchers.IO) {
        comidaDao.deleteComida(comida)
    }

    // Métodos legacy para compatibilidad
    fun getAllComidas(): Flow<List<ComidaEntity>> = comidaDao.getAllComidas()

    suspend fun countDiasConComidaEntre(start: Long, end: Long): Int = withContext(Dispatchers.IO) {
        comidaDao.countDiasConComidaEntre(start, end)
    }
}
