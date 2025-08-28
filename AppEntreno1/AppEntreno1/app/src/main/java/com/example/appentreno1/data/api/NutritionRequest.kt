package com.example.appentreno1.data.api

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

// Petición que envías a fetchNutrition
@JsonClass(generateAdapter = true)
data class NutritionRequest(
    @Json(name = "dishName")
    val dishName: String,

    // Cambiamos a Long para que coincida con NutritionResponse.imageId
    @Json(name = "imageId")
    val imageId: Long,

    // Opcional: si quieres enviar dishId en lugar de imageId, puedes usar este campo
    @Json(name = "dishId")
    val dishId: Int? = null
)
