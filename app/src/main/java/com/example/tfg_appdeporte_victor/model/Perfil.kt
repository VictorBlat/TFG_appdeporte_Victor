package com.example.tfg_appdeporte_victor.model

import kotlinx.serialization.Serializable

@Serializable
data class Perfil(
    val id: String = "",
    val nombre: String = "",
    val ubicacion: String? = null,
    val created_at: String = ""
)