package com.example.tfg_appdeporte_victor.repository

import com.example.tfg_appdeporte_victor.data.SupabaseClient
import com.example.tfg_appdeporte_victor.model.NuevoEvento
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from

class CrearEventoRepository {

    private val client = SupabaseClient.client

    suspend fun crearEvento(evento: NuevoEvento) {
        client
            .from("evento_actividad")
            .insert(evento)
    }

    fun obtenerUsuarioActualId(): String {
        return client.auth.currentUserOrNull()?.id ?: ""
    }
}