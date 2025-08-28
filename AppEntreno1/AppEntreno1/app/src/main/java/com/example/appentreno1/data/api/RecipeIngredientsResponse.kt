// app/src/main/java/com/example/appentreno1/data/api/RecipeIngredientsResponse.kt
package com.example.appentreno1.data.api

import com.squareup.moshi.Json

data class RecipeIngredientsResponse(
    @Json(name = "recognition_results")
    val recognitionResults: List<Ingredient>
)

data class Ingredient(
    val id: Long,
    val name: String,
    val prob: Double
)
