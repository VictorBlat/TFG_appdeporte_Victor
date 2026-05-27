package com.example.tfg_appdeporte_victor.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import kotlinx.coroutines.launch
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.tfg_appdeporte_victor.model.Amigo
import com.example.tfg_appdeporte_victor.model.Perfil
import com.example.tfg_appdeporte_victor.ui.theme.*
import com.example.tfg_appdeporte_victor.viewmodel.AmigosUiState
import com.example.tfg_appdeporte_victor.viewmodel.AmigosViewModel

@Composable
fun AmigosScreen(
    onIrAChat: (chatId: String, chatNombre: String) -> Unit = { _, _ -> },
    viewModel: AmigosViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val notificacion by viewModel.notificacion.collectAsStateWithLifecycle()

    // Mostrar snackbar cuando llega una solicitud en tiempo real
    var mostrarSnackbar by remember { mutableStateOf(false) }
    LaunchedEffect(notificacion) {
        if (notificacion != null) mostrarSnackbar = true
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(GrisClaro)
    ) {
        when (uiState) {
            is AmigosUiState.Loading -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Azul)
                }
            }

            is AmigosUiState.Error -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text((uiState as AmigosUiState.Error).mensaje, color = Rojo)
                        Spacer(Modifier.height(8.dp))
                        Button(
                            onClick = { viewModel.cargarDatos() },
                            colors = ButtonDefaults.buttonColors(containerColor = Azul)
                        ) { Text("Reintentar") }
                    }
                }
            }

            is AmigosUiState.Success -> {
                val datos = uiState as AmigosUiState.Success

                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Solicitudes pendientes recibidas
                    if (datos.solicitudesPendientes.isNotEmpty()) {
                        item {
                            Text(
                                "Solicitudes pendientes (${datos.solicitudesPendientes.size})",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = GrisOscuro
                            )
                        }
                        items(datos.solicitudesPendientes) { solicitud ->
                            SolicitudAmistad(
                                solicitud = solicitud,
                                onAceptar = { viewModel.aceptarSolicitud(solicitud.id) },
                                onRechazar = { viewModel.rechazarSolicitud(solicitud.id) }
                            )
                        }
                        item { Spacer(Modifier.height(4.dp)) }
                    }

                    // Todos los usuarios
                    item {
                        Text(
                            "Descubrir usuarios",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = GrisOscuro
                        )
                    }

                    items(datos.usuarios, key = { it.id }) { usuario ->
                        UsuarioCard(
                            usuario = usuario,
                            estadoAmistad = datos.estadosAmistad[usuario.id] ?: "ninguno",
                            onEnviarSolicitud = { viewModel.enviarSolicitud(usuario.id) },
                            onIrAChat = { chatId, chatNombre -> onIrAChat(chatId, chatNombre) },
                            amigoId = usuario.id
                        )
                    }
                }
            }
        }
    }

    // Snackbar notificación tiempo real
    if (mostrarSnackbar) {
        AlertDialog(
            onDismissRequest = {
                mostrarSnackbar = false
                viewModel.limpiarNotificacion()
            },
            icon = {
                Icon(Icons.Filled.PersonAdd, null, tint = Azul)
            },
            title = { Text("Nueva solicitud de amistad") },
            text = { Text("Alguien quiere ser tu amigo. Ve a solicitudes pendientes para aceptar o rechazar.") },
            confirmButton = {
                Button(
                    onClick = {
                        mostrarSnackbar = false
                        viewModel.limpiarNotificacion()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Azul)
                ) { Text("Ver") }
            }
        )
    }
}

@Composable
private fun SolicitudAmistad(
    solicitud: Amigo,
    onAceptar: () -> Unit,
    onRechazar: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = AzulContainer),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(Azul),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.Person, null, tint = Blanco)
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    "Solicitud de amistad",
                    style = MaterialTheme.typography.titleSmall,
                    color = AzulOscuro,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    "ID: ${solicitud.solicitanteId.take(8)}...",
                    style = MaterialTheme.typography.bodySmall,
                    color = GrisTexto
                )
            }
            Row {
                IconButton(onClick = onAceptar) {
                    Icon(
                        Icons.Filled.Check,
                        contentDescription = "Aceptar",
                        tint = IconoVerde
                    )
                }
                IconButton(onClick = onRechazar) {
                    Icon(
                        Icons.Filled.Close,
                        contentDescription = "Rechazar",
                        tint = Rojo
                    )
                }
            }
        }
    }
}

@Composable
private fun UsuarioCard(
    usuario: Perfil,
    estadoAmistad: String,
    onEnviarSolicitud: () -> Unit,
    onIrAChat: (chatId: String, chatNombre: String) -> Unit = { _, _ -> },
    amigoId: String = ""
) {
    val scope = rememberCoroutineScope()
    val chatRepository = remember { com.example.tfg_appdeporte_victor.repository.ChatRepository() }
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Blanco),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Avatar con inicial
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(AzulContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = usuario.nombre.firstOrNull()?.uppercaseChar()?.toString() ?: "?",
                    fontSize = 20.sp,
                    color = Azul,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = usuario.nombre.ifEmpty { "Usuario" },
                    style = MaterialTheme.typography.titleSmall,
                    color = GrisOscuro,
                    fontWeight = FontWeight.SemiBold
                )
                if (!usuario.ubicacion.isNullOrEmpty()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Filled.LocationOn,
                            null,
                            modifier = Modifier.size(12.dp),
                            tint = GrisTexto
                        )
                        Text(
                            usuario.ubicacion ?: "",
                            style = MaterialTheme.typography.bodySmall,
                            color = GrisTexto
                        )
                    }
                }
            }

            // Botón según estado de amistad
            when (estadoAmistad) {
                "aceptado" -> {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = IconoVerde.copy(alpha = 0.12f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Filled.Check,
                                    null,
                                    modifier = Modifier.size(14.dp),
                                    tint = IconoVerde
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    "Amigos",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = IconoVerde
                                )
                            }
                        }
                        Spacer(Modifier.width(6.dp))
                        IconButton(
                            onClick = {
                                scope.launch {
                                    try {
                                        val chatId = chatRepository.crearOEntrarChatAmigo(
                                            amigoId,
                                            usuario.nombre.ifEmpty { "Usuario" }
                                        )
                                        onIrAChat(chatId, usuario.nombre.ifEmpty { "Usuario" })
                                    } catch (_: Exception) {}
                                }
                            },
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape)
                                .background(Azul)
                        ) {
                            Icon(
                                Icons.Filled.Chat,
                                contentDescription = "Chatear",
                                tint = Blanco,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
                "pendiente" -> {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = GrisBorde
                    ) {
                        Text(
                            "Pendiente",
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = GrisTexto
                        )
                    }
                }
                else -> {
                    IconButton(
                        onClick = onEnviarSolicitud,
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Azul)
                    ) {
                        Icon(
                            Icons.Filled.Add,
                            contentDescription = "Añadir amigo",
                            tint = Blanco,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }
            }
        }
    }
}