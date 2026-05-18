package com.example.tfg_appdeporte_victor.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class EventoParticipante(
    val id: String = "",
    @SerialName("evento_id")
    val eventoId: String = "",
    @SerialName("usuario_id")
    val usuarioId: String = ""
)