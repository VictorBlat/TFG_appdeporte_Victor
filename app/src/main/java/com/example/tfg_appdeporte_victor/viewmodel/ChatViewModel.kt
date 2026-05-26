package com.example.tfg_appdeporte_victor.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tfg_appdeporte_victor.model.Chat
import com.example.tfg_appdeporte_victor.model.Perfil
import com.example.tfg_appdeporte_victor.repository.ChatRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class ChatConNombre(
    val chat: Chat,
    val nombreVisible: String
)

sealed class ChatListUiState {
    object Loading : ChatListUiState()
    data class Success(val chats: List<ChatConNombre>) : ChatListUiState()
    data class Error(val mensaje: String) : ChatListUiState()
}

sealed class AmigosParaChatState {
    object Loading : AmigosParaChatState()
    data class Success(val amigos: List<Perfil>) : AmigosParaChatState()
    data class Error(val mensaje: String) : AmigosParaChatState()
}

class ChatViewModel : ViewModel() {

    private val repository = ChatRepository()

    private val _uiState = MutableStateFlow<ChatListUiState>(ChatListUiState.Loading)
    val uiState: StateFlow<ChatListUiState> = _uiState

    private val _amigosState = MutableStateFlow<AmigosParaChatState>(AmigosParaChatState.Loading)
    val amigosState: StateFlow<AmigosParaChatState> = _amigosState

    private val _abriendo = MutableStateFlow(false)
    val abriendo: StateFlow<Boolean> = _abriendo

    // Error visible al usuario si falla abrir chat
    private val _errorAbrir = MutableStateFlow<String?>(null)
    val errorAbrir: StateFlow<String?> = _errorAbrir

    init {
        cargarChats()
        cargarAmigos()
    }

    fun cargarChats() {
        viewModelScope.launch {
            _uiState.value = ChatListUiState.Loading
            try {
                val chats = repository.obtenerMisChats()
                val chatsConNombre = chats.map { chat ->
                    ChatConNombre(
                        chat = chat,
                        nombreVisible = repository.resolverNombreChat(chat)
                    )
                }
                _uiState.value = ChatListUiState.Success(chatsConNombre)
            } catch (e: Exception) {
                _uiState.value = ChatListUiState.Error(
                    e.message ?: "Error al cargar los chats"
                )
            }
        }
    }

    fun cargarAmigos() {
        viewModelScope.launch {
            _amigosState.value = AmigosParaChatState.Loading
            try {
                val amigos = repository.obtenerPerfilesAmigos()
                _amigosState.value = AmigosParaChatState.Success(amigos)
            } catch (e: Exception) {
                _amigosState.value = AmigosParaChatState.Error(
                    e.message ?: "Error al cargar amigos"
                )
            }
        }
    }

    fun limpiarError() { _errorAbrir.value = null }

    fun abrirChatConAmigo(
        amigoId: String,
        nombreAmigo: String,
        onChatListo: (chatId: String, chatNombre: String) -> Unit
    ) {
        viewModelScope.launch {
            _abriendo.value = true
            _errorAbrir.value = null
            try {
                val chatId = repository.crearOEntrarChatAmigo(amigoId, nombreAmigo)
                // Recargar lista antes de navegar para que aparezca el DM
                cargarChats()
                onChatListo(chatId, nombreAmigo)
            } catch (e: Exception) {
                _errorAbrir.value = e.message ?: "No se pudo abrir el chat"
            } finally {
                _abriendo.value = false
            }
        }
    }
}