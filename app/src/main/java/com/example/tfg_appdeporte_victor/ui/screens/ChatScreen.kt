package com.example.tfg_appdeporte_victor.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.tfg_appdeporte_victor.model.Chat
import com.example.tfg_appdeporte_victor.ui.theme.*
import com.example.tfg_appdeporte_victor.viewmodel.ChatListUiState
import com.example.tfg_appdeporte_victor.viewmodel.ChatViewModel

@Composable
fun ChatScreen(
    onEntrarChat: (chatId: String, chatNombre: String) -> Unit = { _, _ -> },
    viewModel: ChatViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(GrisClaro)
    ) {
        when (uiState) {
            is ChatListUiState.Loading -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Azul)
                }
            }

            is ChatListUiState.Error -> {
                val error = uiState as ChatListUiState.Error
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(error.mensaje, color = Rojo)
                        Spacer(Modifier.height(8.dp))
                        Button(
                            onClick = { viewModel.cargarChats() },
                            colors = ButtonDefaults.buttonColors(containerColor = Azul)
                        ) {
                            Text("Reintentar")
                        }
                    }
                }
            }

            is ChatListUiState.Success -> {
                val chats = (uiState as ChatListUiState.Success).chats

                if (chats.isEmpty()) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("💬", style = MaterialTheme.typography.displayMedium)
                            Spacer(Modifier.height(8.dp))
                            Text(
                                "No tienes conversaciones",
                                style = MaterialTheme.typography.titleMedium,
                                color = GrisOscuro
                            )
                            Text(
                                "Únete a un evento para chatear",
                                style = MaterialTheme.typography.bodySmall,
                                color = GrisTexto
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(vertical = 8.dp)
                    ) {
                        items(chats, key = { it.id }) { chat ->
                            ChatCard(
                                chat = chat,
                                onClick = { onEntrarChat(chat.id, chat.nombre) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatCard(
    chat: Chat,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Blanco),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Avatar del chat
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(AzulContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (chat.eventoId != null)
                        Icons.Filled.SportsSoccer
                    else
                        Icons.Filled.Person,
                    contentDescription = null,
                    tint = Azul,
                    modifier = Modifier.size(24.dp)
                )
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = chat.nombre,
                    style = MaterialTheme.typography.titleSmall,
                    color = GrisOscuro,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(Modifier.height(2.dp))
                Text(
                    text = if (chat.eventoId != null) "Chat de evento" else "Conversación",
                    style = MaterialTheme.typography.bodySmall,
                    color = GrisTexto,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Icon(
                Icons.Filled.ChevronRight,
                contentDescription = null,
                tint = GrisTexto,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}