package com.example.tfg_appdeporte_victor.repository

import com.example.tfg_appdeporte_victor.data.SupabaseClient
import com.example.tfg_appdeporte_victor.model.SolicitudSoporte
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from

class SoporteRepository {

    private val client = SupabaseClient.client

    suspend fun enviarIncidencia(tipo: String, asunto: String, descripcion: String) {
        val usuarioId = client.auth.currentUserOrNull()?.id ?: ""

        val asuntoCompleto = "[$tipo] $asunto"

        client.from("solicitud_soporte").insert(
            SolicitudSoporte(
                usuarioId = usuarioId,
                asunto = asuntoCompleto,
                descripcion = descripcion,
                estado = "pendiente"
            )
        )
    }
}