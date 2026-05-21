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

    fun unirseEvento(eventoId: String) {
        viewModelScope.launch {
            try {
                participanteRepo.unirseEvento(eventoId)
                cargarEventos()
            } catch (_: Exception) {}
        }
    }

    fun salirEvento(eventoId: String) {
        viewModelScope.launch {
            try {
                participanteRepo.salirEvento(eventoId)
                cargarEventos()
            } catch (_: Exception) {}
        }
    }
}