package com.example.tfg_appdeporte_victor.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tfg_appdeporte_victor.model.Chat
import com.example.tfg_appdeporte_victor.repository.ChatRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

sealed class ChatListUiState {
    object Loading : ChatListUiState()
    data class Success(val chats: List<Chat>) : ChatListUiState()
    data class Error(val mensaje: String) : ChatListUiState()
}

class ChatViewModel : ViewModel() {

    private val repository = ChatRepository()

    private val _uiState = MutableStateFlow<ChatListUiState>(ChatListUiState.Loading)
    val uiState: StateFlow<ChatListUiState> = _uiState

    init {
        cargarChats()
    }

    fun cargarChats() {
        viewModelScope.launch {
            _uiState.value = ChatListUiState.Loading
            try {
                val chats = repository.obtenerMisChats()
                _uiState.value = ChatListUiState.Success(chats)
            } catch (e: Exception) {
                _uiState.value = ChatListUiState.Error(
                    e.message ?: "Error al cargar los chats"
                )
            }
        }
    }
}