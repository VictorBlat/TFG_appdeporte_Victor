package com.example.tfg_appdeporte_victor.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Amigo(
    val id: String = "",
    @SerialName("solicitante_id")
    val solicitanteId: String = "",
    @SerialName("receptor_id")
    val receptorId: String = "",
    val estado: String = "pendiente",
    @SerialName("created_at")
    val createdAt: String = ""
)