package com.example.tfg_appdeporte_victor.repository

import com.example.tfg_appdeporte_victor.data.SupabaseClient
import com.example.tfg_appdeporte_victor.model.Chat
import com.example.tfg_appdeporte_victor.model.Mensaje
import com.example.tfg_appdeporte_victor.model.Perfil
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

@Serializable
private data class InsertParticipante(
    @SerialName("chat_id") val chatId: String,
    @SerialName("usuario_id") val usuarioId: String
)

class ChatRepository {

    private val client = SupabaseClient.client

    fun obtenerUsuarioActualId(): String =
        client.auth.currentUserOrNull()?.id ?: ""

    // ── Chats del usuario ─────────────────────────────────────────────────────

    suspend fun obtenerMisChats(): List<Chat> {
        val usuarioId = obtenerUsuarioActualId()
        if (usuarioId.isEmpty()) return emptyList()

        val participaciones = client
            .from("chat_participante")
            .select { filter { eq("usuario_id", usuarioId) } }
            .decodeList<Map<String, String>>()

        val chatIds = participaciones.mapNotNull { it["chat_id"] }
        if (chatIds.isEmpty()) return emptyList()

        return client
            .from("chat")
            .select { filter { isIn("id", chatIds) } }
            .decodeList<Chat>()
    }

    // ── Mensajes ──────────────────────────────────────────────────────────────

    suspend fun obtenerMensajes(chatId: String): List<Mensaje> {
        return client
            .from("mensaje")
            .select {
                filter { eq("chat_id", chatId) }
                order("fecha_hora", Order.ASCENDING)
            }
            .decodeList<Mensaje>()
    }

    suspend fun enviarMensaje(chatId: String, contenido: String) {
        val usuarioId = obtenerUsuarioActualId()
        if (usuarioId.isEmpty()) throw Exception("No hay sesión activa")
        client.from("mensaje").insert(
            Mensaje(chatId = chatId, emisorId = usuarioId, contenido = contenido)
        )
    }

    // ── Chat de evento ────────────────────────────────────────────────────────

    suspend fun crearOEntrarChatEvento(eventoId: String, nombreEvento: String): String {
        if (obtenerUsuarioActualId().isEmpty()) throw Exception("No hay sesión activa")

        val resultado = client.postgrest.rpc(
            "crear_o_entrar_chat_evento",
            buildJsonObject {
                put("p_evento_id", eventoId)
                put("p_nombre", nombreEvento)
            }
        )
        return resultado.data.trim().removeSurrounding("\"")
    }

    // ── Chat privado con amigo ────────────────────────────────────────────────

    suspend fun crearOEntrarChatAmigo(amigoId: String, nombreAmigo: String): String {
        val usuarioId = obtenerUsuarioActualId()
        if (usuarioId.isEmpty()) throw Exception("No hay sesión activa")

        val ids = listOf(usuarioId, amigoId).sorted()
        val claveUnica = "dm|${ids[0]}|${ids[1]}"

        val resultado = client.postgrest.rpc(
            "crear_o_entrar_chat_dm",
            buildJsonObject { put("clave", claveUnica) }
        )
        return resultado.data.trim().removeSurrounding("\"")
    }

    // ── Amigos ────────────────────────────────────────────────────────────────

    suspend fun obtenerPerfilesAmigos(): List<Perfil> {
        val usuarioId = obtenerUsuarioActualId()
        if (usuarioId.isEmpty()) return emptyList()

        val amigos = client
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
            .decodeList<com.example.tfg_appdeporte_victor.model.Amigo>()

        val amigoIds = amigos.map { a ->
            if (a.solicitanteId == usuarioId) a.receptorId else a.solicitanteId
        }
        if (amigoIds.isEmpty()) return emptyList()

        return client
            .from("perfiles")
            .select { filter { isIn("id", amigoIds) } }
            .decodeList<Perfil>()
    }

    // ── Resolver nombre legible ───────────────────────────────────────────────

    // Los chats de evento se guardan como "deporte|titulo" → "⚽ Partido del domingo"
    // Los DMs se guardan como "dm|uuid1|uuid2" → nombre del otro usuario

    suspend fun resolverNombreChat(chat: Chat): String {
        val nombre = chat.nombre

        // Chat de evento: nombre formato "deporte|titulo"
        if (chat.eventoId != null) {
            val partes = nombre.split("|")
            return if (partes.size == 2) {
                val emoji = emojiParaDeporte(partes[0])
                "$emoji ${partes[1]}"
            } else nombre
        }

        // DM: nombre formato "dm|uuid1|uuid2"
        if (nombre.startsWith("dm|")) {
            val usuarioId = obtenerUsuarioActualId()
            val partes = nombre.removePrefix("dm|").split("|")
            if (partes.size == 2) {
                val otroId = if (partes[0] == usuarioId) partes[1] else partes[0]
                if (otroId.isNotBlank()) {
                    return try {
                        client.from("perfiles")
                            .select { filter { eq("id", otroId) } }
                            .decodeList<Perfil>()
                            .firstOrNull()
                            ?.nombre?.ifEmpty { "Usuario" } ?: "Usuario"
                    } catch (_: Exception) { "Chat privado" }
                }
            }
        }

        return nombre
    }

    private fun emojiParaDeporte(deporte: String): String {
        return when (deporte.lowercase().trim()) {
            "fútbol", "futbol" -> "⚽"
            "baloncesto", "basket" -> "🏀"
            "tenis" -> "🎾"
            "pádel", "padel" -> "🏓"
            "running", "correr" -> "🏃"
            "ciclismo", "bici" -> "🚴"
            "natación", "natacion" -> "🏊"
            "voleibol" -> "🏐"
            else -> "🏃"
        }
    }

    // ── El receptor se une al chat cuando lo abre ─────────────────────────────

    suspend fun entrarChatComoReceptor(chatId: String) {
        entrarChatSiNoParticipa(chatId, obtenerUsuarioActualId())
    }

    // ── Interno ───────────────────────────────────────────────────────────────

    private suspend fun entrarChatSiNoParticipa(chatId: String, usuarioId: String) {
        if (usuarioId.isBlank()) return
        try {
            val yaParticipa = client
                .from("chat_participante")
                .select { filter {
                    eq("chat_id", chatId)
                    eq("usuario_id", usuarioId)
                }}
                .decodeList<Map<String, String>>()
                .isNotEmpty()
            if (!yaParticipa) {
                client.from("chat_participante").insert(
                    InsertParticipante(chatId = chatId, usuarioId = usuarioId)
                )
            }
        } catch (_: Exception) {}
    }
}