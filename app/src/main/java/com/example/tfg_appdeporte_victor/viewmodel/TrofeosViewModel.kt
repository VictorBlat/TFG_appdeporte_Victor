package com.example.tfg_appdeporte_victor.viewmodel

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tfg_appdeporte_victor.model.Mision
import com.example.tfg_appdeporte_victor.repository.AmigosRepository
import com.example.tfg_appdeporte_victor.repository.EventoParticipanteRepository
import com.example.tfg_appdeporte_victor.repository.MisionesRepository
import com.example.tfg_appdeporte_victor.repository.RachaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class TrofeosUiState {
    object Loading : TrofeosUiState()
    data class Success(
        val misiones: List<Mision>,
        val totalTrofeos: Int
    ) : TrofeosUiState()
    data class Error(val mensaje: String) : TrofeosUiState()
}

@RequiresApi(Build.VERSION_CODES.O)
class TrofeosViewModel : ViewModel() {

    private val misionesRepo = MisionesRepository()
    private val rachaRepo = RachaRepository()
    private val eventosRepo = EventoParticipanteRepository()
    private val amigosRepo = AmigosRepository()

    private val _uiState = MutableStateFlow<TrofeosUiState>(TrofeosUiState.Loading)
    val uiState: StateFlow<TrofeosUiState> = _uiState

    init {
        cargarMisiones()
    }

    @RequiresApi(Build.VERSION_CODES.O)
    fun cargarMisiones() {
        viewModelScope.launch {
            _uiState.value = TrofeosUiState.Loading
            try {
                val diasConectado = rachaRepo.obtenerTotalDiasConectado()
                val rachaActual = rachaRepo.obtenerRachaActual()
                val eventosParticipados = eventosRepo.obtenerTotalEventosParticipados()
                val totalAmigos = amigosRepo.obtenerAmigos().size

                val misiones = misionesRepo.obtenerProgresoMisiones(
                    diasConectado = diasConectado,
                    eventosParticipados = eventosParticipados,
                    totalAmigos = totalAmigos,
                    rachaActual = rachaActual
                )

                _uiState.value = TrofeosUiState.Success(
                    misiones = misiones,
                    totalTrofeos = misionesRepo.calcularTotalTrofeos(misiones)
                )
            } catch (e: Exception) {
                _uiState.value = TrofeosUiState.Error(
                    e.message ?: "Error al cargar misiones"
                )
            }
        }
    }
}