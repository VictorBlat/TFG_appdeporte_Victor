package com.example.tfg_appdeporte_victor.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tfg_appdeporte_victor.model.Mensaje
import com.example.tfg_appdeporte_victor.repository.ChatRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class ChatConversacionUiState {
    object Loading : ChatConversacionUiState()
    data class Success(val mensajes: List<Mensaje>) : ChatConversacionUiState()
    data class Error(val mensaje: String) : ChatConversacionUiState()
}

class ChatConversacionViewModel : ViewModel() {

    private val repository = ChatRepository()

    private val _uiState = MutableStateFlow<ChatConversacionUiState>(ChatConversacionUiState.Loading)
    val uiState: StateFlow<ChatConversacionUiState> = _uiState

    private val _mensajeActual = MutableStateFlow("")
    val mensajeActual: StateFlow<String> = _mensajeActual

    private val _enviando = MutableStateFlow(false)
    val enviando: StateFlow<Boolean> = _enviando

    private var chatIdActual: String = ""
    private var pollingJob: Job? = null

    fun inicializar(chatId: String) {
        chatIdActual = chatId
        // Registrarse como participante del chat (necesario para el receptor del DM)
        viewModelScope.launch {
            repository.entrarChatComoReceptor(chatId)
        }
        cargarMensajes()
        iniciarPolling()
    }

    private fun cargarMensajes() {
        viewModelScope.launch {
            try {
                val mensajes = repository.obtenerMensajes(chatIdActual)
                _uiState.value = ChatConversacionUiState.Success(mensajes)
            } catch (e: Exception) {
                _uiState.value = ChatConversacionUiState.Error(
                    e.message ?: "Error al cargar mensajes"
                )
            }
        }
    }

    private fun iniciarPolling() {
        pollingJob?.cancel()
        pollingJob = viewModelScope.launch {
            while (true) {
                delay(5_000)
                try {
                    val mensajes = repository.obtenerMensajes(chatIdActual)
                    _uiState.value = ChatConversacionUiState.Success(mensajes)
                } catch (_: Exception) {}
            }
        }
    }

    fun onMensajeChange(valor: String) {
        _mensajeActual.value = valor
    }

    fun enviarMensaje() {
        val contenido = _mensajeActual.value.trim()
        if (contenido.isEmpty()) return

        viewModelScope.launch {
            _enviando.value = true
            _mensajeActual.value = ""
            try {
                repository.enviarMensaje(chatIdActual, contenido)
                val mensajes = repository.obtenerMensajes(chatIdActual)
                _uiState.value = ChatConversacionUiState.Success(mensajes)
            } catch (e: Exception) {
                _mensajeActual.value = contenido
            } finally {
                _enviando.value = false
            }
        }
    }

    fun obtenerUsuarioActualId() = repository.obtenerUsuarioActualId()

    override fun onCleared() {
        super.onCleared()
        pollingJob?.cancel()
    }
}