package com.example.tfg_appdeporte_victor.viewmodel

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tfg_appdeporte_victor.model.EventoResumen
import com.example.tfg_appdeporte_victor.repository.AmigosRepository
import com.example.tfg_appdeporte_victor.repository.EventoParticipanteRepository
import com.example.tfg_appdeporte_victor.repository.HomeRepository
import com.example.tfg_appdeporte_victor.repository.RachaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import com.example.tfg_appdeporte_victor.repository.MisionesRepository

data class HomeStats(
    val totalEventos: Int = 0,
    val totalAmigos: Int = 0,
    val rachaActual: Int = 0,
    val totalTrofeos: Int = 0
)

sealed class HomeUiState {
    object Loading : HomeUiState()
    data class Success(
        val eventos: List<EventoResumen>,
        val deportes: List<String>,
        val stats: HomeStats,
        val eventosUnidos: Set<String>
    ) : HomeUiState()
    data class Error(val mensaje: String) : HomeUiState()
}

@RequiresApi(Build.VERSION_CODES.O)
class HomeViewModel : ViewModel() {

    private val homeRepo = HomeRepository()
    private val rachaRepo = RachaRepository()
    private val amigosRepo = AmigosRepository()
    private val participanteRepo = EventoParticipanteRepository()

    private val misionesRepo = MisionesRepository()

    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val uiState: StateFlow<HomeUiState> = _uiState

    init {
        cargarDatos()
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun cargarDatos() {
        viewModelScope.launch {
            _uiState.value = HomeUiState.Loading
            try {
                rachaRepo.registrarConexionHoy()

                val eventos = homeRepo.obtenerEventosCercanos()
                val deportes = homeRepo.obtenerDeportesDestacados()
                val racha = rachaRepo.obtenerRachaActual()
                val totalDias = rachaRepo.obtenerTotalDiasConectado()
                val amigos = amigosRepo.obtenerAmigos()
                val eventosParticipados = participanteRepo.obtenerTotalEventosParticipados()

                // Calcular trofeos igual que TrofeosViewModel
                val misiones = misionesRepo.obtenerProgresoMisiones(
                    diasConectado = totalDias,
                    eventosParticipados = eventosParticipados,
                    totalAmigos = amigos.size,
                    rachaActual = racha
                )
                val totalTrofeos = misionesRepo.calcularTotalTrofeos(misiones)

                val eventosUnidos = mutableSetOf<String>()
                eventos.forEach { evento ->
                    if (participanteRepo.estaUnido(evento.id)) {
                        eventosUnidos.add(evento.id)
                    }
                }

                _uiState.value = HomeUiState.Success(
                    eventos = eventos,
                    deportes = deportes,
                    stats = HomeStats(
                        totalEventos = eventos.size,
                        totalAmigos = amigos.size,
                        rachaActual = racha,
                        totalTrofeos = totalTrofeos  // <- ahora real
                    ),
                    eventosUnidos = eventosUnidos
                )
            } catch (e: Exception) {
                _uiState.value = HomeUiState.Error(
                    e.message ?: "Error al cargar los datos"
                )
            }
        }
    }

    fun unirseEvento(eventoId: String) {
        viewModelScope.launch {
            try {
                participanteRepo.unirseEvento(eventoId)
                cargarDatos() // Recargar para reflejar cambios
            } catch (e: Exception) {
                // Ya estaba unido o error
            }
        }
    }

    fun salirEvento(eventoId: String) {
        viewModelScope.launch {
            try {
                participanteRepo.salirEvento(eventoId)
                cargarDatos() // Recargar para reflejar cambios
            } catch (e: Exception) {
                // Error al salir
            }
        }
    }
}