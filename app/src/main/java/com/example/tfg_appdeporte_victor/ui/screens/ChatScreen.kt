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
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.tfg_appdeporte_victor.model.Perfil
import com.example.tfg_appdeporte_victor.ui.theme.*
import com.example.tfg_appdeporte_victor.viewmodel.AmigosParaChatState
import com.example.tfg_appdeporte_victor.viewmodel.ChatConNombre
import com.example.tfg_appdeporte_victor.viewmodel.ChatListUiState
import com.example.tfg_appdeporte_victor.viewmodel.ChatViewModel

@Composable
fun ChatScreen(
    onEntrarChat: (chatId: String, chatNombre: String) -> Unit = { _, _ -> },
    viewModel: ChatViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val amigosState by viewModel.amigosState.collectAsStateWithLifecycle()
    val abriendo by viewModel.abriendo.collectAsStateWithLifecycle()
    val errorAbrir by viewModel.errorAbrir.collectAsStateWithLifecycle()

    var tabSeleccionado by remember { mutableStateOf(0) }

    errorAbrir?.let { msg ->
        AlertDialog(
            onDismissRequest = { viewModel.limpiarError() },
            title = { Text("No se pudo abrir el chat") },
            text = { Text(msg) },
            confirmButton = {
                TextButton(onClick = { viewModel.limpiarError() }) { Text("OK") }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(GrisClaro)
    ) {
        TabRow(
            selectedTabIndex = tabSeleccionado,
            containerColor = Blanco,
            contentColor = Azul
        ) {
            listOf("Eventos", "Amigos").forEachIndexed { index, titulo ->
                Tab(
                    selected = tabSeleccionado == index,
                    onClick = { tabSeleccionado = index },
                    text = {
                        Text(
                            titulo,
                            fontWeight = if (tabSeleccionado == index) FontWeight.Bold else FontWeight.Normal
                        )
                    }
                )
            }
        }

        when (tabSeleccionado) {
            0 -> TabEventos(
                uiState = uiState,
                onEntrarChat = onEntrarChat,
                onReintentar = { viewModel.cargarChats() }
            )
            1 -> TabAmigos(
                amigosState = amigosState,
                uiState = uiState,
                abriendo = abriendo,
                onReintentar = { viewModel.cargarAmigos() },
                onAbrirChat = { amigo ->
                    viewModel.abrirChatConAmigo(
                        amigoId = amigo.id,
                        nombreAmigo = amigo.nombre.ifEmpty { "Usuario" },
                        onChatListo = { chatId, chatNombre -> onEntrarChat(chatId, chatNombre) }
                    )
                },
                onEntrarChatExistente = onEntrarChat
            )
        }
    }

    if (abriendo) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(GrisOscuro.copy(alpha = 0.3f)),
            contentAlignment = Alignment.Center
        ) {
            Card(shape = RoundedCornerShape(16.dp)) {
                Row(
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp), color = Azul)
                    Text("Abriendo chat...", color = GrisOscuro)
                }
            }
        }
    }
}

// ── Pestaña Eventos ───────────────────────────────────────────────────────────

@Composable
private fun TabEventos(
    uiState: ChatListUiState,
    onEntrarChat: (chatId: String, chatNombre: String) -> Unit,
    onReintentar: () -> Unit
) {
    when (uiState) {
        is ChatListUiState.Loading -> {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Azul)
            }
        }
        is ChatListUiState.Error -> {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(uiState.mensaje, color = Rojo)
                    Spacer(Modifier.height(8.dp))
                    Button(onClick = onReintentar, colors = ButtonDefaults.buttonColors(containerColor = Azul)) {
                        Text("Reintentar")
                    }
                }
            }
        }
        is ChatListUiState.Success -> {
            // Solo los chats de evento (eventoId != null)
            val chatsEvento = uiState.chats.filter { it.chat.eventoId != null }
            if (chatsEvento.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("🏃", style = MaterialTheme.typography.displayMedium)
                        Spacer(Modifier.height(8.dp))
                        Text(
                            "No estás en ningún evento",
                            style = MaterialTheme.typography.titleMedium,
                            color = GrisOscuro
                        )
                        Text(
                            "Únete a un evento para ver su chat aquí",
                            style = MaterialTheme.typography.bodySmall,
                            color = GrisTexto
                        )
                    }
                }
            } else {
                LazyColumn(contentPadding = PaddingValues(vertical = 8.dp)) {
                    items(chatsEvento, key = { it.chat.id }) { chatConNombre ->
                        EventoChatCard(
                            chatConNombre = chatConNombre,
                            onClick = { onEntrarChat(chatConNombre.chat.id, chatConNombre.nombreVisible) }
                        )
                    }
                }
            }
        }
    }
}

// ── Pestaña Amigos ────────────────────────────────────────────────────────────

@Composable
private fun TabAmigos(
    amigosState: AmigosParaChatState,
    uiState: ChatListUiState,
    abriendo: Boolean,
    onReintentar: () -> Unit,
    onAbrirChat: (Perfil) -> Unit,
    onEntrarChatExistente: (chatId: String, chatNombre: String) -> Unit
) {
    // Chats DM existentes (para mostrar los que ya están abiertos)
    val chatsDM = if (uiState is ChatListUiState.Success)
        uiState.chats.filter { it.chat.eventoId == null && it.chat.nombre.startsWith("dm|") }
    else emptyList()

    when (amigosState) {
        is AmigosParaChatState.Loading -> {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Azul)
            }
        }
        is AmigosParaChatState.Error -> {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(amigosState.mensaje, color = Rojo)
                    Spacer(Modifier.height(8.dp))
                    Button(onClick = onReintentar, colors = ButtonDefaults.buttonColors(containerColor = Azul)) {
                        Text("Reintentar")
                    }
                }
            }
        }
        is AmigosParaChatState.Success -> {
            val amigos = amigosState.amigos
            if (amigos.isEmpty() && chatsDM.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("👥", style = MaterialTheme.typography.displayMedium)
                        Spacer(Modifier.height(8.dp))
                        Text("Aún no tienes amigos", style = MaterialTheme.typography.titleMedium, color = GrisOscuro)
                        Text("Añade amigos desde la sección Amigos", style = MaterialTheme.typography.bodySmall, color = GrisTexto)
                    }
                }
            } else {
                LazyColumn(contentPadding = PaddingValues(vertical = 8.dp)) {
                    // Conversaciones DM abiertas
                    if (chatsDM.isNotEmpty()) {
                        item {
                            SeccionHeader("Conversaciones")
                        }
                        items(chatsDM, key = { "dm_${it.chat.id}" }) { dm ->
                            DMChatCard(
                                nombreVisible = dm.nombreVisible,
                                onClick = { onEntrarChatExistente(dm.chat.id, dm.nombreVisible) }
                            )
                        }
                    }
                    // Lista de amigos para iniciar nuevo chat
                    if (amigos.isNotEmpty()) {
                        item {
                            SeccionHeader("Amigos")
                        }
                        items(amigos, key = { "amigo_${it.id}" }) { amigo ->
                            AmigoCard(
                                amigo = amigo,
                                enabled = !abriendo,
                                onClick = { onAbrirChat(amigo) }
                            )
                        }
                    }
                }
            }
        }
    }
}

// ── Componentes ───────────────────────────────────────────────────────────────

@Composable
private fun SeccionHeader(texto: String) {
    Text(
        text = texto,
        style = MaterialTheme.typography.labelMedium,
        color = GrisTexto,
        fontWeight = FontWeight.SemiBold,
        modifier = Modifier.padding(horizontal = 20.dp, vertical = 8.dp)
    )
}

@Composable
private fun EventoChatCard(chatConNombre: ChatConNombre, onClick: () -> Unit) {
    // nombreVisible = "⚽ Partido del domingo"
    val partes = chatConNombre.nombreVisible.split(" ", limit = 2)
    val emoji = if (partes.size == 2 && partes[0].length <= 2) partes[0] else "🏃"
    val titulo = if (partes.size == 2 && partes[0].length <= 2) partes[1] else chatConNombre.nombreVisible

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Blanco),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(48.dp).clip(CircleShape).background(AzulContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(emoji, fontSize = 22.sp)
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = titulo,
                    style = MaterialTheme.typography.titleSmall,
                    color = GrisOscuro,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = "Chat de evento",
                    style = MaterialTheme.typography.bodySmall,
                    color = GrisTexto
                )
            }
            Icon(Icons.Filled.ChevronRight, null, tint = GrisTexto, modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
private fun DMChatCard(nombreVisible: String, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Blanco),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(48.dp).clip(CircleShape).background(AzulContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = nombreVisible.firstOrNull()?.uppercaseChar()?.toString() ?: "?",
                    fontSize = 20.sp, color = Azul, fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = nombreVisible,
                    style = MaterialTheme.typography.titleSmall,
                    color = GrisOscuro,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text("Mensaje directo", style = MaterialTheme.typography.bodySmall, color = GrisTexto)
            }
            Icon(Icons.Filled.ChevronRight, null, tint = GrisTexto, modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
private fun AmigoCard(amigo: Perfil, enabled: Boolean, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .clickable(enabled = enabled) { onClick() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Blanco),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier.size(48.dp).clip(CircleShape).background(AzulContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = amigo.nombre.firstOrNull()?.uppercaseChar()?.toString() ?: "?",
                    fontSize = 20.sp, color = Azul, fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = amigo.nombre.ifEmpty { "Usuario" },
                    style = MaterialTheme.typography.titleSmall,
                    color = GrisOscuro,
                    fontWeight = FontWeight.SemiBold
                )
                if (!amigo.ubicacion.isNullOrEmpty()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.LocationOn, null, modifier = Modifier.size(12.dp), tint = GrisTexto)
                        Text(amigo.ubicacion ?: "", style = MaterialTheme.typography.bodySmall, color = GrisTexto)
                    }
                }
            }
            Icon(
                Icons.Filled.Chat, "Abrir chat",
                tint = if (enabled) Azul else GrisTexto,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}