package com.example.tfg_appdeporte_victor.repository

import android.os.Build
import androidx.annotation.RequiresApi
import com.example.tfg_appdeporte_victor.data.SupabaseClient
import com.example.tfg_appdeporte_victor.model.RachaUsuario
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import java.time.LocalDate

class RachaRepository {

    private val client = SupabaseClient.client

    fun obtenerUsuarioActualId(): String =
        client.auth.currentUserOrNull()?.id ?: ""

    @RequiresApi(Build.VERSION_CODES.O)
    suspend fun registrarConexionHoy() {
        val usuarioId = obtenerUsuarioActualId()
        val hoy = LocalDate.now().toString()
        try {
            client.from("racha_usuario").insert(
                RachaUsuario(usuarioId = usuarioId, fecha = hoy)
            )
        } catch (_: Exception) {

        }
    }

    @RequiresApi(Build.VERSION_CODES.O)
    suspend fun obtenerRachaActual(): Int {
        val usuarioId = obtenerUsuarioActualId()
        val fechas = client
            .from("racha_usuario")
            .select {
                filter { eq("usuario_id", usuarioId) }
                order("fecha", Order.DESCENDING)
            }
            .decodeList<RachaUsuario>()
            .map { it.fecha }

        if (fechas.isEmpty()) return 0

        var racha = 1
        var fechaActual = LocalDate.parse(fechas[0])
        val hoy = LocalDate.now()

        if (fechaActual.isBefore(hoy.minusDays(1))) return 0

        for (i in 1 until fechas.size) {
            val fechaAnterior = LocalDate.parse(fechas[i])
            if (fechaActual.minusDays(1) == fechaAnterior) {
                racha++
                fechaActual = fechaAnterior
            } else {
                break
            }
        }
        return racha
    }

    suspend fun obtenerTotalDiasConectado(): Int {
        val usuarioId = obtenerUsuarioActualId()
        return client
            .from("racha_usuario")
            .select { filter { eq("usuario_id", usuarioId) } }
            .decodeList<RachaUsuario>()
            .size
    }
}