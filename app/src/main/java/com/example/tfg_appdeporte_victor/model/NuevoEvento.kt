package com.example.tfg_appdeporte_victor.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class NuevoEvento(
    val titulo: String,
    val deporte: String,
    val descripcion: String,
    val ubicacion: String,
    val fecha: String,
    val hora: String,
    @SerialName("creador_id")
    val creadorId: String,
    val participantes: Int = 1,
    @SerialName("max_participantes")
    val maxParticipantes: Int,
    val latitud: Double,
    val longitud: Double,
    val emoji: String
)