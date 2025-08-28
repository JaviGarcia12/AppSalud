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
class NutricionRepository @Inject constructor(
    private val comidaDao: ComidaDao,
    private val api: LogMealApiService
) {

    /** Devuelve todas las comidas ordenadas por fecha (descendente). */
    fun getAllComidas(): Flow<List<ComidaEntity>> =
        comidaDao.getAllComidas()

    /** Inserta una comida y retorna su ID. */
    suspend fun insertComida(comida: ComidaEntity): Long =
        comidaDao.insertComida(comida)

    /** Borra la comida indicada. */
    suspend fun deleteComida(comida: ComidaEntity) =
        comidaDao.deleteComida(comida)

    suspend fun recognizeDish(authHeader: String, modelVersion: String, image: MultipartBody.Part): RecognitionResponse =
        withContext(Dispatchers.IO) {
            val response = api.recognizeDish(authHeader = authHeader, modelVersion = modelVersion, image = image)
            if (response.isSuccessful) {
                response.body() ?: throw Exception("RecognitionResponse.body() is null")
            } else {
                throw Exception("Error recognizeDish: ${response.code()} – ${response.message()}")
            }
        }

    suspend fun fetchNutrition(authHeader: String, modelVersion: String, nutritionRequest: NutritionRequest): NutritionResponse =
        withContext(Dispatchers.IO) {
            val response = api.fetchNutrition(authHeader = authHeader, modelVersion = modelVersion, nutritionRequest = nutritionRequest)
            if (response.isSuccessful) {
                response.body() ?: throw Exception("NutritionResponse.body() is null")
            } else {
                throw Exception("Error fetchNutrition: ${response.code()} – ${response.message()}")
            }
        }
}
