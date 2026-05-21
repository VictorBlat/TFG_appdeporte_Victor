package com.example.tfg_appdeporte_victor.repository

import com.example.tfg_appdeporte_victor.data.SupabaseClient
import com.example.tfg_appdeporte_victor.model.EventoActividad
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order

class ActividadesRepository {

    private val client = SupabaseClient.client

    suspend fun obtenerEventos(): List<EventoActividad> {
        return client
            .from("evento_con_creador")
            .select {
                order("fecha", Order.ASCENDING)
            }
            .decodeList<EventoActividad>()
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