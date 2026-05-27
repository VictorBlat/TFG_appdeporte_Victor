package com.example.tfg_appdeporte_victor.repository

import com.example.tfg_appdeporte_victor.data.SupabaseClient
import com.example.tfg_appdeporte_victor.model.Mision
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import java.time.Instant

@Serializable
private data class MisionSupabase(
    val id: String = "",
    val usuario_id: String = "",
    val mision_id: String = "",
    val completada: Boolean = false,
    val progreso: Int = 0
)

class MisionesRepository {

    private val client = SupabaseClient.client

    fun obtenerUsuarioActualId(): String =
        client.auth.currentUserOrNull()?.id ?: ""

    // Definición estática de todas las misiones disponibles
    fun obtenerMisionesDisponibles(): List<Mision> = listOf(
        Mision(
            id = "dias_conectado_5",
            titulo = "Constante",
            descripcion = "Conéctate 5 días a la app",
            meta = 5, trofeos = 1, emoji = "📅"
        ),
        Mision(
            id = "dias_conectado_10",
            titulo = "Habitual",
            descripcion = "Conéctate 10 días a la app",
            meta = 10, trofeos = 2, emoji = "🗓️"
        ),
        Mision(
            id = "dias_conectado_30",
            titulo = "Veterano",
            descripcion = "Conéctate 30 días a la app",
            meta = 30, trofeos = 5, emoji = "🏅"
        ),
        Mision(
            id = "eventos_participado_1",
            titulo = "Primer evento",
            descripcion = "Únete a tu primer evento deportivo",
            meta = 1, trofeos = 1, emoji = "🎯"
        ),
        Mision(
            id = "eventos_participado_3",
            titulo = "Deportista",
            descripcion = "Participa en 3 eventos deportivos",
            meta = 3, trofeos = 2, emoji = "⚽"
        ),
        Mision(
            id = "eventos_participado_10",
            titulo = "Campeón",
            descripcion = "Participa en 10 eventos deportivos",
            meta = 10, trofeos = 5, emoji = "🏆"
        ),
        Mision(
            id = "amigos_1",
            titulo = "Primer amigo",
            descripcion = "Añade a tu primer amigo",
            meta = 1, trofeos = 1, emoji = "🤝"
        ),
        Mision(
            id = "amigos_5",
            titulo = "Popular",
            descripcion = "Añade 5 amigos",
            meta = 5, trofeos = 3, emoji = "👥"
        ),
        Mision(
            id = "racha_7",
            titulo = "Racha de fuego",
            descripcion = "Mantén una racha de 7 días",
            meta = 7, trofeos = 3, emoji = "🔥"
        )
    )

    // Obtener progreso de misiones del usuario
    suspend fun obtenerProgresoMisiones(
        diasConectado: Int,
        eventosParticipados: Int,
        totalAmigos: Int,
        rachaActual: Int
    ): List<Mision> {
        val usuarioId = obtenerUsuarioActualId()

        // Obtener misiones ya completadas en Supabase
        val misionesGuardadas = try {
            client.from("mision_usuario")
                .select { filter { eq("usuario_id", usuarioId) } }
                .decodeList<MisionSupabase>()
        } catch (_: Exception) {
            emptyList()
        }

        val misionesCompletadasIds = misionesGuardadas
            .filter { it.completada }
            .map { it.mision_id }
            .toSet()

        return obtenerMisionesDisponibles().map { mision ->
            val progreso = when {
                mision.id.startsWith("dias_conectado") -> diasConectado
                mision.id.startsWith("eventos_participado") -> eventosParticipados
                mision.id.startsWith("amigos") -> totalAmigos
                mision.id.startsWith("racha") -> rachaActual
                else -> 0
            }
            val completada = mision.id in misionesCompletadasIds ||
                    progreso >= mision.meta

            // Si se acaba de completar y no estaba guardada, guardarla
            if (completada && mision.id !in misionesCompletadasIds) {
                try {
                    completarMision(mision.id)
                } catch (_: Exception) {}
            }

            mision.copy(
                progreso = minOf(progreso, mision.meta),
                completada = completada
            )
        }
    }

    private suspend fun completarMision(misionId: String) {
        val usuarioId = obtenerUsuarioActualId()
        try {
            client.from("mision_usuario").insert(
                buildJsonObject {
                    put("usuario_id", usuarioId)
                    put("mision_id", misionId)
                    put("completada", true)
                    put("completada_at", Instant.now().toString())
                }
            )
        } catch (_: Exception) {
            // Ya existía, actualizar
            client.from("mision_usuario").update(
                buildJsonObject {
                    put("completada", true)
                    put("completada_at", Instant.now().toString())
                }
            ) {
                filter {
                    eq("usuario_id", usuarioId)
                    eq("mision_id", misionId)
                }
            }
        }
    }

    // Total de trofeos ganados
    fun calcularTotalTrofeos(misiones: List<Mision>): Int {
        return misiones
            .filter { it.completada }
            .sumOf { it.trofeos }
    }
}