package com.example.tfg_appdeporte_victor.repository

import com.example.tfg_appdeporte_victor.data.SupabaseClient
import com.example.tfg_appdeporte_victor.model.EventoResumen
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Modelo interno para decodificar desde Supabase
@Serializable
private data class EventoSupabase(
    val id: String = "",
    val titulo: String = "",
    val deporte: String = "",
    val ubicacion: String = "",
    val fecha: String = "",
    val hora: String = "",
    val participantes: Int = 0,
    @SerialName("max_participantes")
    val maxParticipantes: Int = 10,
    val emoji: String = "🏃",
    val latitud: Double = 0.0,
    val longitud: Double = 0.0
)

class HomeRepository {

    private val client = SupabaseClient.client

    suspend fun obtenerEventosCercanos(): List<EventoResumen> {
        val eventosRaw = client
            .from("evento_actividad")
            .select {
                order("fecha", Order.ASCENDING)
                limit(10)
            }
            .decodeList<EventoSupabase>()

        return eventosRaw.map { evento ->
            EventoResumen(
                id = evento.id,
                titulo = evento.titulo,
                deporte = evento.deporte,
                ubicacion = evento.ubicacion,
                fecha = evento.fecha,
                hora = evento.hora,
                participantes = evento.participantes,
                maxParticipantes = evento.maxParticipantes,
                emoji = evento.emoji.ifEmpty { obtenerEmojiDeporte(evento.deporte) }
            )
        }
    }

    fun obtenerDeportesDestacados(): List<String> {
        return listOf(
            "⚽ Fútbol",
            "🎾 Tenis",
            "🏀 Baloncesto",
            "🏃 Running",
            "🚴 Ciclismo",
            "🏊 Natación",
            "🏓 Pádel"
        )
    }

    private fun obtenerEmojiDeporte(deporte: String): String {
        return when (deporte.lowercase()) {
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
}