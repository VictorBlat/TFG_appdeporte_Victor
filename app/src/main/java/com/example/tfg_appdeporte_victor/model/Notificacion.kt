package com.example.tfg_appdeporte_victor.model

data class Notificacion(
    val id: String,
    val tipo: TipoNotificacion,
    val titulo: String,
    val mensaje: String,
    val leida: Boolean = false
)

enum class TipoNotificacion {
    SOLICITUD_AMISTAD,
    NUEVO_EVENTO
}