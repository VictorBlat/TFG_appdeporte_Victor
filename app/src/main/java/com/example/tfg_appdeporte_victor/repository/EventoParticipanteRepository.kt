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

        // Insertar participante
        client.from("evento_participante").insert(
            EventoParticipante(
                eventoId = eventoId,
                usuarioId = usuarioId
            )
        )

        // Obtener info del evento para el nombre del chat (solo eventos normales tienen chat)
        val evento = if (tabla == "evento_actividad") {
            client
                .from("evento_actividad")
                .select { filter { eq("id", eventoId) } }
                .decodeList<EventoInfo>()
                .firstOrNull()
        } else null

        // Incrementar contador en la tabla correcta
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

        // Entrar al chat solo si es un evento normal
        // El nombre incluye el deporte para que la UI pueda mostrar el emoji correcto
        if (evento != null) {
            try {
                val nombreChat = "${evento.deporte}|${evento.titulo}"
                chatRepository.crearOEntrarChatEvento(eventoId, nombreChat)
            } catch (_: Exception) {
                // No bloquear si falla el chat
            }
        }
    }

    suspend fun salirEvento(eventoId: String) {
        val usuarioId = obtenerUsuarioActualId()
        if (usuarioId.isEmpty()) throw Exception("No hay sesión activa")

        val tabla = tablaDelEvento(eventoId)

        // Eliminar participante
        client.from("evento_participante").delete {
            filter {
                eq("evento_id", eventoId)
                eq("usuario_id", usuarioId)
            }
        }

        // Decrementar contador en la tabla correcta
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

        // Salir del chat del evento automáticamente
        try {
            salirChatEvento(eventoId, usuarioId)
        } catch (_: Exception) {
            // No bloquear si falla el chat
        }
    }

    private suspend fun salirChatEvento(eventoId: String, usuarioId: String) {
        // Buscar el chat del evento
        val chats = client
            .from("chat")
            .select { filter { eq("evento_id", eventoId) } }
            .decodeList<com.example.tfg_appdeporte_victor.model.Chat>()

        val chatId = chats.firstOrNull()?.id ?: return

        // Eliminar al usuario del chat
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