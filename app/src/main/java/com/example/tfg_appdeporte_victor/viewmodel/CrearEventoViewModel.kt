package com.example.tfg_appdeporte_victor.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tfg_appdeporte_victor.model.NuevoEvento
import com.example.tfg_appdeporte_victor.repository.CrearEventoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed class CrearEventoUiState {
    object Idle : CrearEventoUiState()
    object Loading : CrearEventoUiState()
    object Success : CrearEventoUiState()
    data class Error(val mensaje: String) : CrearEventoUiState()
}

data class UbicacionSeleccionada(
    val latitud: Double,
    val longitud: Double,
    val direccion: String
)

class CrearEventoViewModel : ViewModel() {

    private val repository = CrearEventoRepository()

    private val _uiState = MutableStateFlow<CrearEventoUiState>(CrearEventoUiState.Idle)
    val uiState: StateFlow<CrearEventoUiState> = _uiState

    private val _ubicacionSeleccionada = MutableStateFlow<UbicacionSeleccionada?>(null)
    val ubicacionSeleccionada: StateFlow<UbicacionSeleccionada?> = _ubicacionSeleccionada

    private val _titulo = MutableStateFlow("")
    val titulo: StateFlow<String> = _titulo

    private val _deporte = MutableStateFlow("")
    val deporte: StateFlow<String> = _deporte

    private val _descripcion = MutableStateFlow("")
    val descripcion: StateFlow<String> = _descripcion

    private val _fecha = MutableStateFlow("")
    val fecha: StateFlow<String> = _fecha

    private val _hora = MutableStateFlow("")
    val hora: StateFlow<String> = _hora

    private val _maxParticipantes = MutableStateFlow("10")
    val maxParticipantes: StateFlow<String> = _maxParticipantes


    val formularioValido: StateFlow<Boolean> = combine(
        _titulo,
        _deporte,
        _fecha,
        _hora,
        _ubicacionSeleccionada
    ) { titulo, deporte, fecha, hora, ubicacion ->
        titulo.isNotBlank() &&
                deporte.isNotBlank() &&
                fecha.isNotBlank() &&
                hora.isNotBlank() &&
                ubicacion != null
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = false
    )

    fun onTituloChange(valor: String) { _titulo.value = valor }
    fun onDeporteChange(valor: String) { _deporte.value = valor }
    fun onDescripcionChange(valor: String) { _descripcion.value = valor }
    fun onFechaChange(valor: String) { _fecha.value = valor }
    fun onHoraChange(valor: String) { _hora.value = valor }
    fun onMaxParticipantesChange(valor: String) { _maxParticipantes.value = valor }

    fun onUbicacionSeleccionada(latitud: Double, longitud: Double, direccion: String = "%.4f, %.4f".format(latitud, longitud)) {
        _ubicacionSeleccionada.value = UbicacionSeleccionada(
            latitud = latitud,
            longitud = longitud,
            direccion = direccion
        )
    }

    fun resetFormulario() {
        _titulo.value = ""
        _deporte.value = ""
        _descripcion.value = ""
        _fecha.value = ""
        _hora.value = ""
        _maxParticipantes.value = "10"
        _ubicacionSeleccionada.value = null
    }

    fun crearEvento() {
        viewModelScope.launch {
            _uiState.value = CrearEventoUiState.Loading
            try {
                val ubicacion = _ubicacionSeleccionada.value
                    ?: throw Exception("Selecciona una ubicación en el mapa")

                val usuarioId = repository.obtenerUsuarioActualId()
                if (usuarioId.isEmpty()) throw Exception("No hay sesión activa")

                val emoji = obtenerEmojiDeporte(_deporte.value)

                val nuevoEvento = NuevoEvento(
                    titulo = _titulo.value.trim(),
                    deporte = _deporte.value,
                    descripcion = _descripcion.value.trim(),
                    ubicacion = ubicacion.direccion,
                    fecha = _fecha.value,
                    hora = _hora.value,
                    creadorId = usuarioId,
                    maxParticipantes = _maxParticipantes.value.toIntOrNull() ?: 10,
                    latitud = ubicacion.latitud,
                    longitud = ubicacion.longitud,
                    emoji = emoji
                )

                repository.crearEvento(nuevoEvento)
                resetFormulario()
                _uiState.value = CrearEventoUiState.Success

            } catch (e: Exception) {
                _uiState.value = CrearEventoUiState.Error(
                    e.message ?: "Error al crear el evento"
                )
            }
        }
    }

    fun resetState() {
        _uiState.value = CrearEventoUiState.Idle
    }

    private fun obtenerEmojiDeporte(deporte: String): String {
        return when (deporte.lowercase()) {
            "fútbol", "futbol" -> "⚽"
            "baloncesto", "basket" -> "🏀"
            "tenis" -> "🎾"
            "pádel", "padel" -> "🏓"
            "running", "correr" -> "🏃"
            "ciclismo", "bici" -> "🚴"
            "natación", "natacion" -> "🏊"
            "voleibol" -> "🏐"
            else -> "🏃"
        }
    }
}