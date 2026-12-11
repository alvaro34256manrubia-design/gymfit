package com.example.gymfit

// Modelo plano (ya no es una entidad de Room).
// El id es el identificador del documento en Firestore.
data class Workout(
    val id: String = "",
    val name: String = "",
    val details: String = ""
)