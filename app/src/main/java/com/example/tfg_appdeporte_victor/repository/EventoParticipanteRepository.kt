package com.example.tfg_appdeporte_victor.repository

import com.example.tfg_appdeporte_victor.data.SupabaseClient
import com.example.tfg_appdeporte_victor.model.EventoParticipante
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

@Serializable
private data class EventoParticipantesRaw(
    val id: String = "",
    val participantes: Int = 0
)

class EventoParticipanteRepository {

    private val client = SupabaseClient.client

    fun obtenerUsuarioActualId(): String =
        client.auth.currentUserOrNull()?.id ?: ""

    suspend fun unirseEvento(eventoId: String) {
        val usuarioId = obtenerUsuarioActualId()
        if (usuarioId.isEmpty()) throw Exception("No hay sesión activa")

        // 1 — Insertar participante
        client.from("evento_participante").insert(
            EventoParticipante(
                eventoId = eventoId,
                usuarioId = usuarioId
            )
        )

        // 2 — Obtener participantes actuales
        val evento = client
            .from("evento_actividad")
            .select {
                filter { eq("id", eventoId) }
            }
            .decodeList<EventoParticipantesRaw>()
            .firstOrNull() ?: return

        // 3 — Incrementar en Supabase
        client.from("evento_actividad").update(
            buildJsonObject {
                put("participantes", evento.participantes + 1)
            }
        ) {
            filter { eq("id", eventoId) }
        }
    }

    suspend fun salirEvento(eventoId: String) {
        val usuarioId = obtenerUsuarioActualId()
        if (usuarioId.isEmpty()) throw Exception("No hay sesión activa")

        // 1 — Eliminar participante
        client.from("evento_participante").delete {
            filter {
                eq("evento_id", eventoId)
                eq("usuario_id", usuarioId)
            }
        }

        // 2 — Obtener participantes actuales
        val evento = client
            .from("evento_actividad")
            .select {
                filter { eq("id", eventoId) }
            }
            .decodeList<EventoParticipantesRaw>()
            .firstOrNull() ?: return

        // 3 — Decrementar en Supabase (mínimo 0)
        client.from("evento_actividad").update(
            buildJsonObject {
                put("participantes", maxOf(0, evento.participantes - 1))
            }
        ) {
            filter { eq("id", eventoId) }
        }
    }

    suspend fun estaUnido(eventoId: String): Boolean {
        val usuarioId = obtenerUsuarioActualId()
        return try {
            client
                .from("evento_participante")
                .select {
                    filter {
                        eq("evento_id", eventoId)
                        eq("usuario_id", usuarioId)
                    }
                }
                .decodeList<EventoParticipante>()
                .isNotEmpty()
        } catch (_: Exception) { false }
    }

    suspend fun obtenerTotalEventosParticipados(): Int {
        val usuarioId = obtenerUsuarioActualId()
        return try {
            client
                .from("evento_participante")
                .select { filter { eq("usuario_id", usuarioId) } }
                .decodeList<EventoParticipante>()
                .size
        } catch (_: Exception) { 0 }
    }
}