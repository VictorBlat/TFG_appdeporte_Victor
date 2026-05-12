package com.example.tfg_appdeporte_victor.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tfg_appdeporte_victor.model.EventoResumen
import com.example.tfg_appdeporte_victor.repository.HomeRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class HomeUiState {
    object Loading : HomeUiState()
    data class Success(
        val eventos: List<EventoResumen>,
        val deportes: List<String>
    ) : HomeUiState()
    data class Error(val mensaje: String) : HomeUiState()
}

class HomeViewModel : ViewModel() {

    private val repository = HomeRepository()

    private val _uiState = MutableStateFlow<HomeUiState>(HomeUiState.Loading)
    val uiState: StateFlow<HomeUiState> = _uiState

    init {
        cargarDatos()
    }

    fun cargarDatos() {
        viewModelScope.launch {
            _uiState.value = HomeUiState.Loading
            try {
                val eventos = repository.obtenerEventosCercanos()
                val deportes = repository.obtenerDeportesDestacados()
                _uiState.value = HomeUiState.Success(
                    eventos = eventos,
                    deportes = deportes
                )
            } catch (e: Exception) {
                _uiState.value = HomeUiState.Error(
                    mensaje = e.message ?: "Error al cargar los datos"
                )
            }
        }
    }
}