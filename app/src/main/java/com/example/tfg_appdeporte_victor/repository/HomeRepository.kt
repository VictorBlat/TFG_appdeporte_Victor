package com.example.tfg_appdeporte_victor.repository

import com.example.tfg_appdeporte_victor.model.EventoResumen

class HomeRepository {

    // Por ahora devuelve datos de ejemplo.
    // Cuando conectes Supabase solo cambias esta función,
    // el ViewModel y la UI no necesitan tocarse.
    suspend fun obtenerEventosCercanos(): List<EventoResumen> {
        return listOf(
            EventoResumen(
                id = "1",
                titulo = "Partido de fútbol 7",
                deporte = "Fútbol",
                ubicacion = "Campo Municipal Norte",
                participantes = 8,
                emoji = "⚽"
            ),
            EventoResumen(
                id = "2",
                titulo = "Ruta en bici por el río",
                deporte = "Ciclismo",
                ubicacion = "Parque Cabecera",
                participantes = 4,
                emoji = "🚴"
            ),
            EventoResumen(
                id = "3",
                titulo = "Pádel dobles",
                deporte = "Pádel",
                ubicacion = "Club Deportivo Centro",
                participantes = 2,
                emoji = "🎾"
            ),
            EventoResumen(
                id = "4",
                titulo = "Running matutino",
                deporte = "Running",
                ubicacion = "Jardines del Turia",
                participantes = 6,
                emoji = "🏃"
            )
        )
    }

    fun obtenerDeportesDestacados(): List<String> {
        return listOf(
            "⚽ Fútbol",
            "🎾 Tenis",
            "🏀 Basket",
            "🏃 Running",
            "🚴 Ciclismo",
            "🏊 Natación"
        )
    }
}