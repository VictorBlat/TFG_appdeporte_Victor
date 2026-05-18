package com.example.tfg_appdeporte_victor.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class RachaUsuario(
    val id: String = "",
    @SerialName("usuario_id")
    val usuarioId: String = "",
    val fecha: String = ""
)