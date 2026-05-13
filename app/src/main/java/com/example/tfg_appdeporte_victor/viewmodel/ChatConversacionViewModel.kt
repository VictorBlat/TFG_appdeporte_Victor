package com.example.tfg_appdeporte_victor.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tfg_appdeporte_victor.model.Mensaje
import com.example.tfg_appdeporte_victor.repository.ChatRepository
import io.github.jan.supabase.realtime.realtime
import com.example.tfg_appdeporte_victor.data.SupabaseClient
import io.github.jan.supabase.realtime.channel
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

    fun inicializar(chatId: String) {
        chatIdActual = chatId
        cargarMensajes(chatId)
        escucharMensajesNuevos(chatId)
    }

    private fun cargarMensajes(chatId: String) {
        viewModelScope.launch {
            _uiState.value = ChatConversacionUiState.Loading
            try {
                val mensajes = repository.obtenerMensajes(chatId)
                _uiState.value = ChatConversacionUiState.Success(mensajes)
            } catch (e: Exception) {
                _uiState.value = ChatConversacionUiState.Error(
                    e.message ?: "Error al cargar mensajes"
                )
            }
        }
    }

    private fun escucharMensajesNuevos(chatId: String) {
        viewModelScope.launch {
            try {
                // Conectar el canal de Realtime
                val channel = SupabaseClient.client.realtime.channel("chat-$chatId")
                channel.subscribe()

                repository.escucharMensajes(chatId).collect { nuevoMensaje ->
                    val estadoActual = _uiState.value
                    if (estadoActual is ChatConversacionUiState.Success) {
                        _uiState.value = ChatConversacionUiState.Success(
                            estadoActual.mensajes + nuevoMensaje
                        )
                    }
                }
            } catch (e: Exception) {
                // Realtime no disponible, solo carga inicial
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
            try {
                repository.enviarMensaje(chatIdActual, contenido)
                _mensajeActual.value = ""
            } catch (e: Exception) {
                // Manejar error de envío
            } finally {
                _enviando.value = false
            }
        }
    }

    fun obtenerUsuarioActualId() = repository.obtenerUsuarioActualId()

    override fun onCleared() {
        super.onCleared()
        viewModelScope.launch {
            try {
                SupabaseClient.client.realtime.channel("chat-$chatIdActual").unsubscribe()
            } catch (_: Exception) {}
        }
    }
}