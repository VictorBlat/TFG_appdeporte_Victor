package com.example.tfg_appdeporte_victor.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tfg_appdeporte_victor.model.Perfil
import com.example.tfg_appdeporte_victor.model.PerfilDeportivo
import com.example.tfg_appdeporte_victor.repository.PerfilRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class PerfilUiState {
    object Loading : PerfilUiState()
    data class Success(
        val perfil: Perfil,
        val deportes: List<PerfilDeportivo>,
        val email: String
    ) : PerfilUiState()
    data class Error(val mensaje: String) : PerfilUiState()
}

sealed class PerfilAccionState {
    object Idle : PerfilAccionState()
    object Loading : PerfilAccionState()
    object Success : PerfilAccionState()
    data class Error(val mensaje: String) : PerfilAccionState()
}

class PerfilViewModel : ViewModel() {

    private val repository = PerfilRepository()

    private val _uiState = MutableStateFlow<PerfilUiState>(PerfilUiState.Loading)
    val uiState: StateFlow<PerfilUiState> = _uiState

    private val _accionState = MutableStateFlow<PerfilAccionState>(PerfilAccionState.Idle)
    val accionState: StateFlow<PerfilAccionState> = _accionState

    // Campos editables
    private val _nombre = MutableStateFlow("")
    val nombre: StateFlow<String> = _nombre

    private val _ubicacion = MutableStateFlow("")
    val ubicacion: StateFlow<String> = _ubicacion

    private val _modoEdicion = MutableStateFlow(false)
    val modoEdicion: StateFlow<Boolean> = _modoEdicion

    init {
        cargarPerfil()
    }

    fun cargarPerfil() {
        viewModelScope.launch {
            _uiState.value = PerfilUiState.Loading
            try {
                val perfil = repository.obtenerPerfil()
                val deportes = repository.obtenerDeportesUsuario()
                val email = repository.obtenerEmailActual()

                if (perfil != null) {
                    _nombre.value = perfil.nombre
                    _ubicacion.value = perfil.ubicacion ?: ""
                    _uiState.value = PerfilUiState.Success(
                        perfil = perfil,
                        deportes = deportes,
                        email = email
                    )
                } else {
                    _uiState.value = PerfilUiState.Error("No se encontró el perfil")
                }
            } catch (e: Exception) {
                _uiState.value = PerfilUiState.Error(
                    e.message ?: "Error al cargar el perfil"
                )
            }
        }
    }

    fun onNombreChange(valor: String) { _nombre.value = valor }
    fun onUbicacionChange(valor: String) { _ubicacion.value = valor }

    fun toggleModoEdicion() {
        _modoEdicion.value = !_modoEdicion.value
        // Si cancela edición, restaura valores originales
        if (!_modoEdicion.value) {
            val estadoActual = _uiState.value
            if (estadoActual is PerfilUiState.Success) {
                _nombre.value = estadoActual.perfil.nombre
                _ubicacion.value = estadoActual.perfil.ubicacion ?: ""
            }
        }
    }

    fun guardarPerfil() {
        viewModelScope.launch {
            _accionState.value = PerfilAccionState.Loading
            try {
                repository.actualizarPerfil(
                    nombre = _nombre.value.trim(),
                    ubicacion = _ubicacion.value.trim()
                )
                _modoEdicion.value = false
                _accionState.value = PerfilAccionState.Success
                cargarPerfil()
            } catch (e: Exception) {
                _accionState.value = PerfilAccionState.Error(
                    e.message ?: "Error al guardar el perfil"
                )
            }
        }
    }

    fun agregarDeporte(deporte: String, nivel: String) {
        viewModelScope.launch {
            try {
                repository.agregarDeporte(deporte, nivel)
                cargarPerfil()
            } catch (e: Exception) {
                _accionState.value = PerfilAccionState.Error(
                    e.message ?: "Error al añadir deporte"
                )
            }
        }
    }

    fun eliminarDeporte(id: String) {
        viewModelScope.launch {
            try {
                repository.eliminarDeporte(id)
                cargarPerfil()
            } catch (e: Exception) {
                _accionState.value = PerfilAccionState.Error(
                    e.message ?: "Error al eliminar deporte"
                )
            }
        }
    }

    fun cerrarSesion(onCerrado: () -> Unit) {
        viewModelScope.launch {
            try {
                repository.cerrarSesion()
                onCerrado()
            } catch (e: Exception) {
                _accionState.value = PerfilAccionState.Error(
                    e.message ?: "Error al cerrar sesión"
                )
            }
        }
    }

    fun resetAccionState() {
        _accionState.value = PerfilAccionState.Idle
    }
}