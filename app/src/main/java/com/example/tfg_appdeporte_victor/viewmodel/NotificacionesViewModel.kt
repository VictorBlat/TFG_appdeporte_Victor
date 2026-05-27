package com.example.tfg_appdeporte_victor.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tfg_appdeporte_victor.data.SupabaseClient
import com.example.tfg_appdeporte_victor.model.Notificacion
import com.example.tfg_appdeporte_victor.model.TipoNotificacion
import com.example.tfg_appdeporte_victor.repository.AmigosRepository
import io.github.jan.supabase.realtime.PostgresAction
import io.github.jan.supabase.realtime.channel
import io.github.jan.supabase.realtime.postgresChangeFlow
import io.github.jan.supabase.realtime.realtime
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlinx.serialization.json.jsonPrimitive
import java.util.UUID

class NotificacionesViewModel : ViewModel() {

    private val amigosRepo = AmigosRepository()

    private val _notificaciones = MutableStateFlow<List<Notificacion>>(emptyList())
    val notificaciones: StateFlow<List<Notificacion>> = _notificaciones

    private val _mostrarPanel = MutableStateFlow(false)
    val mostrarPanel: StateFlow<Boolean> = _mostrarPanel

    val hayNotificacionesSinLeer: Boolean
        get() = _notificaciones.value.any { !it.leida }

    init {
        escucharSolicitudesAmistad()
        escucharEventosNuevos()
    }

    private fun escucharSolicitudesAmistad() {
        viewModelScope.launch {
            try {
                val usuarioId = amigosRepo.obtenerUsuarioActualId()
                if (usuarioId.isEmpty()) return@launch

                val channel = SupabaseClient.client.realtime
                    .channel("notif-amigos-$usuarioId")
                channel.subscribe()

                amigosRepo.escucharSolicitudesNuevas()
                    .collect { solicitud ->
                        if (solicitud.receptorId == usuarioId) {
                            añadirNotificacion(
                                Notificacion(
                                    id = UUID.randomUUID().toString(),
                                    tipo = TipoNotificacion.SOLICITUD_AMISTAD,
                                    titulo = "Nueva solicitud de amistad",
                                    mensaje = "Alguien quiere ser tu amigo"
                                )
                            )
                        }
                    }
            } catch (_: Exception) {}
        }
    }

    private fun escucharEventosNuevos() {
        viewModelScope.launch {
            try {
                val channel = SupabaseClient.client.realtime
                    .channel("notif-eventos")
                channel.subscribe()

                channel.postgresChangeFlow<PostgresAction.Insert>("public") {
                    table = "evento_actividad"
                }.collect { action ->
                    val titulo = action.record["titulo"]
                        ?.jsonPrimitive?.content ?: "Nuevo evento"
                    val deporte = action.record["deporte"]
                        ?.jsonPrimitive?.content ?: ""

                    añadirNotificacion(
                        Notificacion(
                            id = UUID.randomUUID().toString(),
                            tipo = TipoNotificacion.NUEVO_EVENTO,
                            titulo = "Nuevo evento disponible",
                            mensaje = "$titulo${if (deporte.isNotEmpty()) " · $deporte" else ""}"
                        )
                    )
                }
            } catch (_: Exception) {}
        }
    }

    private fun añadirNotificacion(notificacion: Notificacion) {
        _notificaciones.value = listOf(notificacion) + _notificaciones.value
    }

    fun togglePanel() {
        _mostrarPanel.value = !_mostrarPanel.value
    }

    fun cerrarPanel() {
        _mostrarPanel.value = false
    }

    fun marcarTodasLeidas() {
        _notificaciones.value = _notificaciones.value.map { it.copy(leida = true) }
    }

    fun eliminarNotificacion(id: String) {
        _notificaciones.value = _notificaciones.value.filter { it.id != id }
    }

    override fun onCleared() {
        super.onCleared()
        viewModelScope.launch {
            try {
                val usuarioId = amigosRepo.obtenerUsuarioActualId()
                SupabaseClient.client.realtime
                    .channel("notif-amigos-$usuarioId")
                    .unsubscribe()
                SupabaseClient.client.realtime
                    .channel("notif-eventos")
                    .unsubscribe()
            } catch (_: Exception) {}
        }
    }
}