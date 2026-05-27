package com.example.tfg_appdeporte_victor.model

import kotlinx.serialization.Serializable

@Serializable
data class EventoResumen(
    val id: String = "",
    val titulo: String = "",
    val deporte: String = "",
    val ubicacion: String = "",
    val fecha: String = "",
    val hora: String = "",
    val participantes: Int = 0,
    val maxParticipantes: Int = 10,
    val emoji: String = "🏃"
)