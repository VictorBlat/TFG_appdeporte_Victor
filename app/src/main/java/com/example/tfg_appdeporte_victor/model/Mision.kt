package com.example.tfg_appdeporte_victor.model

data class Mision(
    val id: String,
    val titulo: String,
    val descripcion: String,
    val meta: Int,
    val progreso: Int = 0,
    val completada: Boolean = false,
    val trofeos: Int,
    val emoji: String
)