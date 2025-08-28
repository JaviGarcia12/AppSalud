// app/src/main/java/com/example/appentreno1/data/model/Usuario.kt
package com.example.appentreno1.data.model

/**
 * Modelo de datos para el usuario.
 *
 * @param pesoKg             Peso en kilogramos (por ejemplo: 70.0).
 * @param alturaCm           Altura en centímetros (por ejemplo: 175.0).
 * @param edadAnos           Edad en años (por ejemplo: 25).
 * @param sexo               "H" para hombre, "M" para mujer.
 * @param factorActividad    Factor de actividad (por ejemplo: 1.2, 1.55, etc.).
 * @param objetivoCalorico   "mantener" | "perder" | "ganar".
 */
data class Usuario(
    val pesoKg: Double,
    val alturaCm: Double,
    val edadAnos: Int,
    val sexo: String,
    val factorActividad: Double,
    val objetivoCalorico: String
)
