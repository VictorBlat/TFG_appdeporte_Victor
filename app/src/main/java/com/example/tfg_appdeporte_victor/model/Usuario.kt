package com.example.tfg_appdeporte_victor.model

import kotlinx.serialization.Serializable

@Serializable
data class Usuario(
    val id: String = "",
    val email: String = "",
    val nombre: String = ""
)