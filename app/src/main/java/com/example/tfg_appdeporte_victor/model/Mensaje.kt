package com.example.tfg_appdeporte_victor.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Mensaje(
    val id: String = "",
    @SerialName("chat_id")
    val chatId: String = "",
    @SerialName("emisor_id")
    val emisorId: String = "",
    val contenido: String = "",
    @SerialName("fecha_hora")
    val fechaHora: String = ""
)