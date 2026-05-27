package com.example.tfg_appdeporte_victor.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tfg_appdeporte_victor.model.Amigo
import com.example.tfg_appdeporte_victor.model.Perfil
import com.example.tfg_appdeporte_victor.repository.AmigosRepository
import io.github.jan.supabase.realtime.realtime
import com.example.tfg_appdeporte_victor.data.SupabaseClient
import io.github.jan.supabase.realtime.channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class AmigosUiState {
    object Loading : AmigosUiState()
    data class Success(
        val usuarios: List<Perfil>,
        val amigos: List<Amigo>,
        val solicitudesPendientes: List<Amigo>,
        val estadosAmistad: Map<String, String>
    ) : AmigosUiState()
    data class Error(val mensaje: String) : AmigosUiState()
}

class AmigosViewModel : ViewModel() {

    private val repository = AmigosRepository()

    private val _uiState = MutableStateFlow<AmigosUiState>(AmigosUiState.Loading)
    val uiState: StateFlow<AmigosUiState> = _uiState

    private val _notificacion = MutableStateFlow<String?>(null)
    val notificacion: StateFlow<String?> = _notificacion

    init {
        cargarDatos()
        escucharSolicitudes()
    }

    fun cargarDatos() {
        viewModelScope.launch {
            _uiState.value = AmigosUiState.Loading
            try {
                val usuarios = repository.obtenerTodosUsuarios()
                val amigos = repository.obtenerAmigos()
                val solicitudes = repository.obtenerSolicitudesPendientes()

                // Obtener estado de amistad con cada usuario
                val estados = mutableMapOf<String, String>()
                usuarios.forEach { usuario ->
                    estados[usuario.id] = repository.obtenerEstadoAmistad(usuario.id)
                }

                _uiState.value = AmigosUiState.Success(
                    usuarios = usuarios,
                    amigos = amigos,
                    solicitudesPendientes = solicitudes,
                    estadosAmistad = estados
                )
            } catch (e: Exception) {
                _uiState.value = AmigosUiState.Error(
                    e.message ?: "Error al cargar usuarios"
                )
            }
        }
    }

    fun enviarSolicitud(receptorId: String) {
        viewModelScope.launch {
            try {
                repository.enviarSolicitud(receptorId)
                cargarDatos()
            } catch (_: Exception) {}
        }
    }

    fun aceptarSolicitud(amigoId: String) {
        viewModelScope.launch {
            try {
                repository.aceptarSolicitud(amigoId)
                _notificacion.value = null
                cargarDatos()
            } catch (_: Exception) {}
        }
    }

    fun rechazarSolicitud(amigoId: String) {
        viewModelScope.launch {
            try {
                repository.rechazarSolicitud(amigoId)
                _notificacion.value = null
                cargarDatos()
            } catch (_: Exception) {}
        }
    }

    private fun escucharSolicitudes() {
        viewModelScope.launch {
            try {
                val usuarioId = repository.obtenerUsuarioActualId()
                val channel = SupabaseClient.client.realtime
                    .channel("amigos-$usuarioId")
                channel.subscribe()

                repository.escucharSolicitudesNuevas()
                    .collect { solicitud ->
                        if (solicitud.receptorId == usuarioId) {
                            _notificacion.value = solicitud.solicitanteId
                            cargarDatos()
                        }
                    }
            } catch (_: Exception) {}
        }
    }

    fun limpiarNotificacion() {
        _notificacion.value = null
    }

    override fun onCleared() {
        super.onCleared()
        viewModelScope.launch {
            try {
                val usuarioId = repository.obtenerUsuarioActualId()
                SupabaseClient.client.realtime
                    .channel("amigos-$usuarioId")
                    .unsubscribe()
            } catch (_: Exception) {}
        }
    }
}