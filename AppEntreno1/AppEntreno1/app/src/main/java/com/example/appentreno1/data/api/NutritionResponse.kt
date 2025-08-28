package com.example.appentreno1.data.api

import com.squareup.moshi.Json
import com.squareup.moshi.JsonClass

// -----------------------------------------------------------------------------
// Data class principal que mapea la respuesta completa de fetchNutrition
// -----------------------------------------------------------------------------
@JsonClass(generateAdapter = true)
data class NutritionResponse(
    @Json(name = "foodName")
    val foodName: String,

    @Json(name = "hasNutritionalInfo")
    val hasNutritionalInfo: Boolean,

    @Json(name = "ids")
    val ids: Int,

    @Json(name = "imageId")
    val imageId: Long,

    @Json(name = "image_nutri_score")
    val imageNutriScore: ImageNutriScore?,

    // El objeto “nutritional_info” NO incluye serving_size; lo parseamos en FreeNutritionInfo
    @Json(name = "nutritional_info")
    val nutritionalInfo: FreeNutritionInfo,

    // “serving_size” está en la raíz del JSON (al mismo nivel que nutritional_info)
    @Json(name = "serving_size")
    val servingSize: Double
)

// -----------------------------------------------------------------------------
// ImagenNutriScore: puntaje global del alimento (por ejemplo, “A”, 82, etc.)
// -----------------------------------------------------------------------------
@JsonClass(generateAdapter = true)
data class ImageNutriScore(
    @Json(name = "nutri_score_category")
    val category: String,

    @Json(name = "nutri_score_standardized")
    val score: Int
)

// -----------------------------------------------------------------------------
// FreeNutritionInfo: mapea únicamente lo que hay dentro de “nutritional_info”
// No contiene servingSize aquí dentro; ese campo está en NutritionResponse.
// -----------------------------------------------------------------------------
@JsonClass(generateAdapter = true)
data class FreeNutritionInfo(
    @Json(name = "calories")
    val calories: Double,

    // “dailyIntakeReference” suele venir como un objeto cuyas claves son e.g. "CHOCDF", "ENERC_KCAL", etc.
    @Json(name = "dailyIntakeReference")
    val dailyIntakeReference: Map<String, DailyReferenceLevel>,

    // “totalNutrients” es un Map con cada nutriente
    @Json(name = "totalNutrients")
    val totalNutrients: Map<String, NutrientDetail>
)

// ----------------------------------------------------------------------------
// Cada entrada de “dailyIntakeReference” tiene estas tres propiedades
// ----------------------------------------------------------------------------
@JsonClass(generateAdapter = true)
data class DailyReferenceLevel(
    @Json(name = "label")
    val label: String,

    @Json(name = "level")
    val level: String,

    @Json(name = "percent")
    val percent: Double
)

// ----------------------------------------------------------------------------
// Cada entrada de “totalNutrients” (e.g., “PROCNT”, “CHOCDF”, “FAT”) tiene:
// label, quantity, unit
// ----------------------------------------------------------------------------
@JsonClass(generateAdapter = true)
data class NutrientDetail(
    @Json(name = "label")
    val label: String,

    @Json(name = "quantity")
    val quantity: Double,

    @Json(name = "unit")
    val unit: String
)
