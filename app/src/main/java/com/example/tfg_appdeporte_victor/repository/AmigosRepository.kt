package com.example.tfg_appdeporte_victor.repository

import com.example.tfg_appdeporte_victor.data.SupabaseClient
import com.example.tfg_appdeporte_victor.model.Amigo
import com.example.tfg_appdeporte_victor.model.Perfil
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.realtime.PostgresAction
import io.github.jan.supabase.realtime.channel
import io.github.jan.supabase.realtime.postgresChangeFlow
import io.github.jan.supabase.realtime.realtime
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.jsonPrimitive

class AmigosRepository {

    private val client = SupabaseClient.client

    fun obtenerUsuarioActualId(): String =
        client.auth.currentUserOrNull()?.id ?: ""

    // Obtener todos los usuarios excepto el actual
    suspend fun obtenerTodosUsuarios(): List<Perfil> {
        val usuarioId = obtenerUsuarioActualId()
        return client
            .from("perfiles")
            .select()
            .decodeList<Perfil>()
            .filter { it.id != usuarioId }
    }

    // Obtener amigos aceptados del usuario actual
    suspend fun obtenerAmigos(): List<Amigo> {
        val usuarioId = obtenerUsuarioActualId()
        return client
            .from("amigos")
            .select {
                filter {
                    or {
                        eq("solicitante_id", usuarioId)
                        eq("receptor_id", usuarioId)
                    }
                    eq("estado", "aceptado")
                }
            }
            .decodeList<Amigo>()
    }

    // Solicitudes pendientes recibidas
    suspend fun obtenerSolicitudesPendientes(): List<Amigo> {
        val usuarioId = obtenerUsuarioActualId()
        return client
            .from("amigos")
            .select {
                filter {
                    eq("receptor_id", usuarioId)
                    eq("estado", "pendiente")
                }
            }
            .decodeList<Amigo>()
    }

    // Enviar solicitud de amistad
    suspend fun enviarSolicitud(receptorId: String) {
        val usuarioId = obtenerUsuarioActualId()
        client.from("amigos").insert(
            Amigo(
                solicitanteId = usuarioId,
                receptorId = receptorId,
                estado = "pendiente"
            )
        )
    }

    // Aceptar solicitud
    suspend fun aceptarSolicitud(amigoId: String) {
        client.from("amigos").update(
            mapOf("estado" to "aceptado")
        ) {
            filter { eq("id", amigoId) }
        }
    }

    // Rechazar solicitud
    suspend fun rechazarSolicitud(amigoId: String) {
        client.from("amigos").update(
            mapOf("estado" to "rechazado")
        ) {
            filter { eq("id", amigoId) }
        }
    }

    // Comprobar si ya son amigos o hay solicitud pendiente
    suspend fun obtenerEstadoAmistad(otroUsuarioId: String): String {
        val usuarioId = obtenerUsuarioActualId()
        val relaciones = client
            .from("amigos")
            .select {
                filter {
                    or {
                        and {
                            eq("solicitante_id", usuarioId)
                            eq("receptor_id", otroUsuarioId)
                        }
                        and {
                            eq("solicitante_id", otroUsuarioId)
                            eq("receptor_id", usuarioId)
                        }
                    }
                }
            }
            .decodeList<Amigo>()

        return relaciones.firstOrNull()?.estado ?: "ninguno"
    }

    // Escuchar solicitudes en tiempo real
    fun escucharSolicitudesNuevas(): Flow<Amigo> {
        val usuarioId = obtenerUsuarioActualId()
        return client.realtime
            .channel("amigos-$usuarioId")
            .postgresChangeFlow<PostgresAction.Insert>("public") {
                table = "amigos"
            }
            .map { action ->
                val record = action.record
                Amigo(
                    id = record["id"]?.jsonPrimitive?.content ?: "",
                    solicitanteId = record["solicitante_id"]?.jsonPrimitive?.content ?: "",
                    receptorId = record["receptor_id"]?.jsonPrimitive?.content ?: "",
                    estado = record["estado"]?.jsonPrimitive?.content ?: "pendiente"
                )
            }
    }
}