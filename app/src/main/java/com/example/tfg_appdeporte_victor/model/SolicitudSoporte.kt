package com.example.tfg_appdeporte_victor.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class SolicitudSoporte(
    val id: String = "",
    @SerialName("usuario_id")
    val usuarioId: String = "",
    val asunto: String = "",
    val descripcion: String = "",
    val estado: String = "pendiente",
    @SerialName("created_at")
    val createdAt: String = "",
    @SerialName("resuelto_at")
    val resueltoAt: String? = null
)