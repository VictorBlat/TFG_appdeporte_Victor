package com.example.tfg_appdeporte_victor.repository

import com.example.tfg_appdeporte_victor.data.SupabaseClient
import com.example.tfg_appdeporte_victor.model.EventoParticipante
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

@Serializable
private data class EventoContador(
    val id: String = "",
    val participantes: Int = 0
)

@Serializable
private data class EventoInfo(
    val id: String = "",
    val titulo: String = "",
    val deporte: String = "",
    val emoji: String = "🏃"
)

class EventoParticipanteRepository {

    private val client = SupabaseClient.client
    private val chatRepository = ChatRepository()

    fun obtenerUsuarioActualId(): String =
        client.auth.currentUserOrNull()?.id ?: ""

    /** Devuelve la tabla correcta según si el evento existe en evento_actividad o evento_especial */
    private suspend fun tablaDelEvento(eventoId: String): String {
        val enNormales = client
            .from("evento_actividad")
            .select { filter { eq("id", eventoId) } }
            .decodeList<EventoInfo>()
            .isNotEmpty()
        return if (enNormales) "evento_actividad" else "evento_especial"
    }

    suspend fun unirseEvento(eventoId: String) {
        val usuarioId = obtenerUsuarioActualId()
        if (usuarioId.isEmpty()) throw Exception("No hay sesión activa")

        val tabla = tablaDelEvento(eventoId)

        client.from("evento_participante").insert(
            EventoParticipante(
                eventoId = eventoId,
                usuarioId = usuarioId
            )
        )

        val evento = if (tabla == "evento_actividad") {
            client
                .from("evento_actividad")
                .select { filter { eq("id", eventoId) } }
                .decodeList<EventoInfo>()
                .firstOrNull()
        } else null

        val contador = client
            .from(tabla)
            .select { filter { eq("id", eventoId) } }
            .decodeList<EventoContador>()
            .firstOrNull() ?: return

        client.from(tabla).update(
            buildJsonObject { put("participantes", contador.participantes + 1) }
        ) {
            filter { eq("id", eventoId) }
        }

        if (evento != null) {
            try {
                val nombreChat = "${evento.deporte}|${evento.titulo}"
                chatRepository.crearOEntrarChatEvento(eventoId, nombreChat)
            } catch (_: Exception) {
            }
        }
    }

    suspend fun salirEvento(eventoId: String) {
        val usuarioId = obtenerUsuarioActualId()
        if (usuarioId.isEmpty()) throw Exception("No hay sesión activa")

        val tabla = tablaDelEvento(eventoId)

        client.from("evento_participante").delete {
            filter {
                eq("evento_id", eventoId)
                eq("usuario_id", usuarioId)
            }
        }

        val evento = client
            .from(tabla)
            .select { filter { eq("id", eventoId) } }
            .decodeList<EventoContador>()
            .firstOrNull() ?: return

        client.from(tabla).update(
            buildJsonObject { put("participantes", maxOf(0, evento.participantes - 1)) }
        ) {
            filter { eq("id", eventoId) }
        }

        try {
            salirChatEvento(eventoId, usuarioId)
        } catch (_: Exception) {
        }
    }

    private suspend fun salirChatEvento(eventoId: String, usuarioId: String) {
        val chats = client
            .from("chat")
            .select { filter { eq("evento_id", eventoId) } }
            .decodeList<com.example.tfg_appdeporte_victor.model.Chat>()

        val chatId = chats.firstOrNull()?.id ?: return

        client.from("chat_participante").delete {
            filter {
                eq("chat_id", chatId)
                eq("usuario_id", usuarioId)
            }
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