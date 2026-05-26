package com.example.tfg_appdeporte_victor.repository

import com.example.tfg_appdeporte_victor.data.SupabaseClient
import com.example.tfg_appdeporte_victor.model.EventoActividad
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName

/** Representación plana de evento_especial para deserialización */
@Serializable
private data class EventoEspecialRaw(
    val id: String = "",
    val titulo: String = "",
    val tipo: String = "",
    val descripcion: String = "",
    val ubicacion: String = "",
    val fecha: String = "",
    val hora: String = "",
    @SerialName("admin_creador_id") val adminCreadorId: String = "",
    val participantes: Int = 0,
    @SerialName("max_participantes") val maxParticipantes: Int = 100,
    val latitud: Double = 0.0,
    val longitud: Double = 0.0,
    val emoji: String = "⭐"
)

private fun EventoEspecialRaw.toEventoActividad() = EventoActividad(
    id            = id,
    titulo        = titulo,
    deporte       = "⭐ $tipo",   // distingue visualmente los eventos especiales
    descripcion   = descripcion,
    ubicacion     = ubicacion,
    fecha         = fecha,
    hora          = hora,
    creadorId     = adminCreadorId,
    nombreCreador = "SportApp Admin",
    participantes = participantes,
    maxParticipantes = maxParticipantes,
    latitud       = latitud,
    longitud      = longitud,
    emoji         = emoji
)

class ActividadesRepository {

    private val client = SupabaseClient.client

    suspend fun obtenerEventos(): List<EventoActividad> {
        val normales = client
            .from("evento_con_creador")
            .select { order("fecha", Order.ASCENDING) }
            .decodeList<EventoActividad>()

        val especiales = client
            .from("evento_especial")
            .select { order("fecha", Order.ASCENDING) }
            .decodeList<EventoEspecialRaw>()
            .map { it.toEventoActividad() }

        return (normales + especiales).sortedBy { it.fecha }
    }

    suspend fun obtenerEventosPorDeporte(deporte: String): List<EventoActividad> {
        return client
            .from("evento_con_creador")
            .select {
                filter { eq("deporte", deporte) }
                order("fecha", Order.ASCENDING)
            }
            .decodeList<EventoActividad>()
    }

    suspend fun obtenerEventosPorUbicacion(ubicacion: String): List<EventoActividad> {
        return client
            .from("evento_con_creador")
            .select {
                filter { ilike("ubicacion", "%$ubicacion%") }
            }
            .decodeList<EventoActividad>()
    }

    suspend fun obtenerEventosPorFecha(fecha: String): List<EventoActividad> {
        return client
            .from("evento_con_creador")
            .select {
                filter { eq("fecha", fecha) }
            }
            .decodeList<EventoActividad>()
    }

    suspend fun obtenerEventosPorMaxParticipantes(max: Int): List<EventoActividad> {
        return client
            .from("evento_con_creador")
            .select {
                filter { lte("max_participantes", max) }
                order("max_participantes", Order.ASCENDING)
            }
            .decodeList<EventoActividad>()
    }
}