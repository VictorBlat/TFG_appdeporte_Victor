package com.example.tfg_appdeporte_victor.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tfg_appdeporte_victor.model.EventoActividad
import com.example.tfg_appdeporte_victor.repository.ActividadesRepository
import com.example.tfg_appdeporte_victor.repository.EventoParticipanteRepository
import io.github.jan.supabase.auth.auth
import com.example.tfg_appdeporte_victor.data.SupabaseClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class ActividadesUiState {
    object Loading : ActividadesUiState()
    data class Success(
        val eventos: List<EventoActividad>,
        val eventosUnidos: Set<String>
    ) : ActividadesUiState()
    data class Error(val mensaje: String) : ActividadesUiState()
}

sealed class FiltroActividad {
    object Ninguno : FiltroActividad()
    data class PorDeporte(val deporte: String) : FiltroActividad()
    data class PorUbicacion(val ubicacion: String) : FiltroActividad()
    data class PorFecha(val fecha: String) : FiltroActividad()
    data class PorMaxParticipantes(val max: Int) : FiltroActividad()
}

class ActividadesViewModel : ViewModel() {

    private val repository = ActividadesRepository()
    private val participanteRepo = EventoParticipanteRepository()

    private val _uiState = MutableStateFlow<ActividadesUiState>(ActividadesUiState.Loading)
    val uiState: StateFlow<ActividadesUiState> = _uiState

    private val _filtroActual = MutableStateFlow<FiltroActividad>(FiltroActividad.Ninguno)
    val filtroActual: StateFlow<FiltroActividad> = _filtroActual

    private val _mostrarMapa = MutableStateFlow(false)
    val mostrarMapa: StateFlow<Boolean> = _mostrarMapa

    // Estado para mensajes de feedback al usuario (null = sin mensaje)
    private val _mensajeAccion = MutableStateFlow<String?>(null)
    val mensajeAccion: StateFlow<String?> = _mensajeAccion

    // Estado para indicar que una acción de unirse/salir está en progreso
    private val _cargandoAccion = MutableStateFlow<String?>(null) // eventoId en proceso
    val cargandoAccion: StateFlow<String?> = _cargandoAccion

    init {
        cargarEventos()
    }

    fun cargarEventos() {
        viewModelScope.launch {
            _uiState.value = ActividadesUiState.Loading
            try {
                val eventos = when (val filtro = _filtroActual.value) {
                    is FiltroActividad.Ninguno ->
                        repository.obtenerEventos()
                    is FiltroActividad.PorDeporte ->
                        repository.obtenerEventosPorDeporte(filtro.deporte)
                    is FiltroActividad.PorUbicacion ->
                        repository.obtenerEventosPorUbicacion(filtro.ubicacion)
                    is FiltroActividad.PorFecha ->
                        repository.obtenerEventosPorFecha(filtro.fecha)
                    is FiltroActividad.PorMaxParticipantes ->
                        repository.obtenerEventosPorMaxParticipantes(filtro.max)
                }

                // Comprobar eventos unidos
                val eventosUnidos = mutableSetOf<String>()
                eventos.forEach { evento ->
                    if (participanteRepo.estaUnido(evento.id)) {
                        eventosUnidos.add(evento.id)
                    }
                }

                _uiState.value = ActividadesUiState.Success(
                    eventos = eventos,
                    eventosUnidos = eventosUnidos
                )
            } catch (e: Exception) {
                _uiState.value = ActividadesUiState.Error(
                    e.message ?: "Error al cargar actividades"
                )
            }
        }
    }

    fun aplicarFiltroPorDeporte(deporte: String) {
        _filtroActual.value = if (deporte.isEmpty() || deporte == "Todos")
            FiltroActividad.Ninguno
        else
            FiltroActividad.PorDeporte(deporte)
        cargarEventos()
    }

    fun aplicarFiltroPorUbicacion(ubicacion: String) {
        _filtroActual.value = if (ubicacion.isEmpty())
            FiltroActividad.Ninguno
        else
            FiltroActividad.PorUbicacion(ubicacion)
        cargarEventos()
    }

    fun aplicarFiltroPorFecha(fecha: String) {
        _filtroActual.value = if (fecha.isEmpty())
            FiltroActividad.Ninguno
        else
            FiltroActividad.PorFecha(fecha)
        cargarEventos()
    }

    fun aplicarFiltroPorParticipantes(max: Int) {
        _filtroActual.value = FiltroActividad.PorMaxParticipantes(max)
        cargarEventos()
    }

    fun limpiarFiltros() {
        _filtroActual.value = FiltroActividad.Ninguno
        cargarEventos()
    }

    fun toggleVista() {
        _mostrarMapa.value = !_mostrarMapa.value
    }

    fun limpiarMensaje() {
        _mensajeAccion.value = null
    }

    fun unirseEvento(eventoId: String) {
        viewModelScope.launch {
            _cargandoAccion.value = eventoId
            try {
                participanteRepo.unirseEvento(eventoId)
                _mensajeAccion.value = "✅ ¡Te has unido al evento!"
                cargarEventos()
            } catch (e: Exception) {
                val mensaje = when {
                    e.message?.contains("duplicate") == true ||
                            e.message?.contains("unique") == true ->
                        "Ya estás apuntado a este evento"
                    e.message?.contains("sesión") == true ||
                            e.message?.contains("auth") == true ->
                        "Debes iniciar sesión para unirte"
                    else -> "No se pudo unir al evento: ${e.message}"
                }
                _mensajeAccion.value = "❌ $mensaje"
            } finally {
                _cargandoAccion.value = null
            }
        }
    }

    fun salirEvento(eventoId: String) {
        viewModelScope.launch {
            _cargandoAccion.value = eventoId
            try {
                participanteRepo.salirEvento(eventoId)
                _mensajeAccion.value = "👋 Has salido del evento"
                cargarEventos()
            } catch (e: Exception) {
                val mensaje = when {
                    e.message?.contains("sesión") == true ||
                            e.message?.contains("auth") == true ->
                        "Debes iniciar sesión"
                    else -> "No se pudo salir del evento: ${e.message}"
                }
                _mensajeAccion.value = "❌ $mensaje"
            } finally {
                _cargandoAccion.value = null
            }
        }
    }
}