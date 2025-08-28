// app/src/main/java/com/example/appentreno1/data/api/RecognitionResponse.kt
package com.example.appentreno1.data.api

import com.squareup.moshi.JsonClass

/**
 * Data class que se corresponde con la respuesta JSON de:
 * POST https://api.logmeal.es/v2/image/recognition/complete/v1.0
 */
@JsonClass(generateAdapter = true)
data class RecognitionResponse(
    // En v2, Swagger indica que "imageId" viene como entero:
    val imageId: Int,

    // "recognition_results" viene tal cual en JSON, por eso lo nombramos así:
    val recognition_results: List<RecognitionResult>
    // ... si hubiera más campos relevantes, los añadirías aquí
)

@JsonClass(generateAdapter = true)
data class RecognitionResult(
    val id: Int,
    val name: String,
    val prob: Double
    // si quisieras el foodFamily o foodType, los añadirías aquí también
)
