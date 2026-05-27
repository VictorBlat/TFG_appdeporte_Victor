package com.example.tfg_appdeporte_victor.repository

import com.example.tfg_appdeporte_victor.data.SupabaseClient
import com.example.tfg_appdeporte_victor.model.Perfil
import com.example.tfg_appdeporte_victor.model.PerfilDeportivo
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

class PerfilRepository {

    private val client = SupabaseClient.client

    fun obtenerUsuarioActualId(): String {
        return client.auth.currentUserOrNull()?.id ?: ""
    }

    fun obtenerEmailActual(): String {
        return client.auth.currentUserOrNull()?.email ?: ""
    }

    suspend fun obtenerPerfil(): Perfil? {
        val usuarioId = obtenerUsuarioActualId()
        if (usuarioId.isEmpty()) return null

        return try {
            client
                .from("perfiles")
                .select {
                    filter { eq("id", usuarioId) }
                }
                .decodeList<Perfil>()
                .firstOrNull()
        } catch (e: Exception) {
            null
        }
    }

    suspend fun actualizarPerfil(nombre: String, ubicacion: String) {
        val usuarioId = obtenerUsuarioActualId()
        if (usuarioId.isEmpty()) throw Exception("No hay sesión activa")

        client
            .from("perfiles")
            .update(
                buildJsonObject {
                    put("nombre", nombre)
                    put("ubicacion", ubicacion)
                }
            ) {
                filter { eq("id", usuarioId) }
            }
    }

    suspend fun obtenerDeportesUsuario(): List<PerfilDeportivo> {
        val usuarioId = obtenerUsuarioActualId()
        if (usuarioId.isEmpty()) return emptyList()

        return client
            .from("perfil_deportivo")
            .select {
                filter { eq("usuario_id", usuarioId) }
            }
            .decodeList<PerfilDeportivo>()
    }

    suspend fun agregarDeporte(deporte: String, nivel: String) {
        val usuarioId = obtenerUsuarioActualId()
        if (usuarioId.isEmpty()) throw Exception("No hay sesión activa")

        client.from("perfil_deportivo").insert(
            PerfilDeportivo(
                usuarioId = usuarioId,
                deporte = deporte,
                nivel = nivel
            )
        )
    }

    suspend fun eliminarDeporte(perfilDeportivoId: String) {
        client
            .from("perfil_deportivo")
            .delete {
                filter { eq("id", perfilDeportivoId) }
            }
    }

    suspend fun cerrarSesion() {
        client.auth.signOut()
    }
}