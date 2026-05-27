package com.example.tfg_appdeporte_victor.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.tfg_appdeporte_victor.model.Mensaje
import com.example.tfg_appdeporte_victor.ui.theme.*
import com.example.tfg_appdeporte_victor.viewmodel.ChatConversacionUiState
import com.example.tfg_appdeporte_victor.viewmodel.ChatConversacionViewModel

@Composable
fun ChatConversacionScreen(
    chatId: String,
    chatNombre: String,
    onVolver: () -> Unit = {},
    viewModel: ChatConversacionViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val mensajeActual by viewModel.mensajeActual.collectAsStateWithLifecycle()
    val enviando by viewModel.enviando.collectAsStateWithLifecycle()
    val listState = rememberLazyListState()
    val usuarioId = viewModel.obtenerUsuarioActualId()

    LaunchedEffect(chatId) {
        viewModel.inicializar(chatId)
    }

    // Scroll automático al último mensaje cuando llegan nuevos
    LaunchedEffect(uiState) {
        if (uiState is ChatConversacionUiState.Success) {
            val mensajes = (uiState as ChatConversacionUiState.Success).mensajes
            if (mensajes.isNotEmpty()) {
                listState.animateScrollToItem(mensajes.size - 1)
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(GrisClaro)
    ) {
        // ── Cabecera con botón volver ─────────────────────────────────────────
        Surface(shadowElevation = 2.dp, color = Blanco) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .statusBarsPadding()
                    .padding(horizontal = 4.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onVolver) {
                    Icon(
                        Icons.Filled.ArrowBack,
                        contentDescription = "Volver",
                        tint = Azul
                    )
                }
                Text(
                    text = chatNombre,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = GrisOscuro,
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // ── Mensajes ──────────────────────────────────────────────────────────
        Box(modifier = Modifier.weight(1f)) {
            when (uiState) {
                is ChatConversacionUiState.Loading -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(color = Azul)
                    }
                }
                is ChatConversacionUiState.Error -> {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(
                                (uiState as ChatConversacionUiState.Error).mensaje,
                                color = Rojo
                            )
                            Spacer(Modifier.height(8.dp))
                            Button(onClick = { viewModel.inicializar(chatId) }) {
                                Text("Reintentar")
                            }
                        }
                    }
                }
                is ChatConversacionUiState.Success -> {
                    val mensajes = (uiState as ChatConversacionUiState.Success).mensajes
                    if (mensajes.isEmpty()) {
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("👋", style = MaterialTheme.typography.displaySmall)
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    "¡Sé el primero en escribir!",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = GrisTexto
                                )
                            }
                        }
                    } else {
                        LazyColumn(
                            state = listState,
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxSize()
                        ) {
                            items(mensajes, key = { it.id }) { mensaje ->
                                BurbujaMensaje(
                                    mensaje = mensaje,
                                    esMio = mensaje.emisorId == usuarioId
                                )
                            }
                        }
                    }
                }
            }
        }

        // ── Barra de escritura ────────────────────────────────────────────────
        Surface(shadowElevation = 8.dp, color = Blanco) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 8.dp)
                    .navigationBarsPadding()
                    .imePadding(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = mensajeActual,
                    onValueChange = { viewModel.onMensajeChange(it) },
                    placeholder = { Text("Escribe un mensaje...") },
                    singleLine = false,
                    maxLines = 4,
                    shape = RoundedCornerShape(24.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Azul,
                        unfocusedBorderColor = GrisBorde
                    ),
                    modifier = Modifier.weight(1f)
                )

                Spacer(Modifier.width(8.dp))

                Box(
                    modifier = Modifier
                        .size(46.dp)
                        .clip(CircleShape)
                        .background(if (mensajeActual.isNotBlank()) Azul else GrisBorde),
                    contentAlignment = Alignment.Center
                ) {
                    IconButton(
                        onClick = { viewModel.enviarMensaje() },
                        enabled = mensajeActual.isNotBlank() && !enviando
                    ) {
                        if (enviando) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                color = Blanco,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(
                                Icons.Filled.Send,
                                contentDescription = "Enviar",
                                tint = if (mensajeActual.isNotBlank()) Blanco else GrisTexto,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BurbujaMensaje(mensaje: Mensaje, esMio: Boolean) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (esMio) Alignment.End else Alignment.Start
    ) {
        Box(
            modifier = Modifier
                .widthIn(max = 280.dp)
                .clip(
                    RoundedCornerShape(
                        topStart = 16.dp,
                        topEnd = 16.dp,
                        bottomStart = if (esMio) 16.dp else 4.dp,
                        bottomEnd = if (esMio) 4.dp else 16.dp
                    )
                )
                .background(if (esMio) Azul else Blanco)
                .padding(horizontal = 12.dp, vertical = 8.dp)
        ) {
            Text(
                text = mensaje.contenido,
                color = if (esMio) Blanco else GrisOscuro,
                style = MaterialTheme.typography.bodyMedium
            )
        }
        Spacer(Modifier.height(2.dp))
        Text(
            text = mensaje.fechaHora.take(16).replace("T", " "),
            style = MaterialTheme.typography.labelSmall,
            color = GrisTexto
        )
    }
}