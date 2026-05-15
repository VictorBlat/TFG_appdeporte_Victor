package com.example.tfg_appdeporte_victor.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class PerfilDeportivo(
    val id: String = "",
    @SerialName("usuario_id")
    val usuarioId: String = "",
    val deporte: String = "",
    val nivel: String = ""
)