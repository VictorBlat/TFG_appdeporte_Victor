package com.example.tfg_appdeporte_victor.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class EventoActividad(
    val id: String = "",
    val titulo: String = "",
    val deporte: String = "",
    val descripcion: String = "",
    val ubicacion: String = "",
    val fecha: String = "",
    val hora: String = "",
    @SerialName("creador_id")
    val creadorId: String = "",
    @SerialName("nombre_creador")
    val nombreCreador: String = "",
    val participantes: Int = 0,
    @SerialName("max_participantes")
    val maxParticipantes: Int = 10,
    val latitud: Double = 0.0,
    val longitud: Double = 0.0,
    val emoji: String = "🏃"
)