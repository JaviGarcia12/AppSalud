package com.example.appentreno1.data.remote

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class LogMealResponse(
    @Json(name = "results")
    val results: List<MealResult>?
)

@JsonClass(generateAdapter = true)
data class MealResult(
    @Json(name = "calories")
    val calories: Double?,
    @Json(name = "carbohydrates")
    val carbohydrates: Double?,
    @Json(name = "protein")
    val protein: Double?,
    @Json(name = "fat")
    val fat: Double?
)
