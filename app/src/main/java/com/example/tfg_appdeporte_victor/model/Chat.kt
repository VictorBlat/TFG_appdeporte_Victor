package com.example.tfg_appdeporte_victor.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Chat(
    val id: String = "",
    val nombre: String = "",
    @SerialName("evento_id")
    val eventoId: String? = null,
    @SerialName("created_at")
    val createdAt: String = ""
)