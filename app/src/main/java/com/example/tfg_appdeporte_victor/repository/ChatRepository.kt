package com.example.tfg_appdeporte_victor.repository

import com.example.tfg_appdeporte_victor.data.SupabaseClient
import com.example.tfg_appdeporte_victor.model.Chat
import com.example.tfg_appdeporte_victor.model.Mensaje
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import io.github.jan.supabase.realtime.PostgresAction
import io.github.jan.supabase.realtime.channel
import io.github.jan.supabase.realtime.postgresChangeFlow
import io.github.jan.supabase.realtime.realtime
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive

class ChatRepository {

    private val client = SupabaseClient.client

    fun obtenerUsuarioActualId(): String {
        return client.auth.currentUserOrNull()?.id ?: ""
    }

    // Obtener chats en los que participa el usuario actual
    suspend fun obtenerMisChats(): List<Chat> {
        val usuarioId = obtenerUsuarioActualId()
        if (usuarioId.isEmpty()) return emptyList()

        // Obtenemos los chat_ids del usuario
        val participaciones = client
            .from("chat_participante")
            .select {
                filter { eq("usuario_id", usuarioId) }
            }
            .decodeList<Map<String, String>>()

        val chatIds = participaciones.mapNotNull { it["chat_id"] }
        if (chatIds.isEmpty()) return emptyList()

        // Obtenemos los chats correspondientes
        return client
            .from("chat")
            .select {
                filter { isIn("id", chatIds) }
            }
            .decodeList<Chat>()
    }

    // Obtener mensajes de un chat
    suspend fun obtenerMensajes(chatId: String): List<Mensaje> {
        return client
            .from("mensaje")
            .select {
                filter { eq("chat_id", chatId) }
                order("fecha_hora", Order.ASCENDING)
            }
            .decodeList<Mensaje>()
    }

    // Enviar mensaje
    suspend fun enviarMensaje(chatId: String, contenido: String) {
        val usuarioId = obtenerUsuarioActualId()
        if (usuarioId.isEmpty()) throw Exception("No hay sesión activa")

        val mensaje = Mensaje(
            chatId = chatId,
            emisorId = usuarioId,
            contenido = contenido
        )
        client.from("mensaje").insert(mensaje)
    }

    // Escuchar mensajes nuevos en tiempo real
    fun escucharMensajes(chatId: String): Flow<Mensaje> {
        return client.realtime
            .channel("chat-$chatId")
            .postgresChangeFlow<PostgresAction.Insert>("public") {
                table = "mensaje"
            }
            .map { action ->
                val record = action.record
                Mensaje(
                    id = record["id"]?.jsonPrimitive?.content ?: "",
                    chatId = record["chat_id"]?.jsonPrimitive?.content ?: "",
                    emisorId = record["emisor_id"]?.jsonPrimitive?.content ?: "",
                    contenido = record["contenido"]?.jsonPrimitive?.content ?: "",
                    fechaHora = record["fecha_hora"]?.jsonPrimitive?.content ?: ""
                )
            }
    }

    // Crear chat para un evento y unir al usuario
    suspend fun crearOEntrarChatEvento(eventoId: String, nombreEvento: String): String {
        val usuarioId = obtenerUsuarioActualId()

        // Buscar si ya existe chat para este evento
        val chatsExistentes = client
            .from("chat")
            .select {
                filter { eq("evento_id", eventoId) }
            }
            .decodeList<Chat>()

        val chatId = if (chatsExistentes.isNotEmpty()) {
            chatsExistentes.first().id
        } else {
            // Crear nuevo chat para el evento
            val nuevosChats = client
                .from("chat")
                .insert(mapOf(
                    "nombre" to nombreEvento,
                    "evento_id" to eventoId
                ))
                .decodeList<Chat>()
            nuevosChats.first().id
        }

        // Unir al usuario si no está ya
        try {
            client.from("chat_participante").insert(
                mapOf(
                    "chat_id" to chatId,
                    "usuario_id" to usuarioId
                )
            )
        } catch (_: Exception) {
            // Ya era participante, ignoramos el error de UNIQUE
        }

        return chatId
    }
}