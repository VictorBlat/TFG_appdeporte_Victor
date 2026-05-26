package com.example.tfg_appdeporte_victor.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.tfg_appdeporte_victor.model.PerfilDeportivo
import com.example.tfg_appdeporte_victor.repository.SoporteRepository
import com.example.tfg_appdeporte_victor.ui.theme.*
import com.example.tfg_appdeporte_victor.viewmodel.PerfilAccionState
import com.example.tfg_appdeporte_victor.viewmodel.PerfilUiState
import com.example.tfg_appdeporte_victor.viewmodel.PerfilViewModel
import kotlinx.coroutines.launch

val nivelesDisponibles = listOf("Principiante", "Intermedio", "Avanzado", "Profesional")

@Composable
fun PerfilScreen(
    onCerrarSesion: () -> Unit = {},
    viewModel: PerfilViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val accionState by viewModel.accionState.collectAsStateWithLifecycle()
    val nombre by viewModel.nombre.collectAsStateWithLifecycle()
    val ubicacion by viewModel.ubicacion.collectAsStateWithLifecycle()
    val modoEdicion by viewModel.modoEdicion.collectAsStateWithLifecycle()

    var mostrarDialogoDeporte by remember { mutableStateOf(false) }
    var mostrarDialogoCerrarSesion by remember { mutableStateOf(false) }
    var mostrarDialogoSoporte by remember { mutableStateOf(false) }
    var mostrarDialogoPrivacidad by remember { mutableStateOf(false) }

    LaunchedEffect(accionState) {
        if (accionState is PerfilAccionState.Success) {
            viewModel.resetAccionState()
        }
    }

    when (uiState) {
        is PerfilUiState.Loading -> {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Azul)
            }
        }

        is PerfilUiState.Error -> {
            val error = uiState as PerfilUiState.Error
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(error.mensaje, color = Rojo)
                    Spacer(Modifier.height(8.dp))
                    Button(
                        onClick = { viewModel.cargarPerfil() },
                        colors = ButtonDefaults.buttonColors(containerColor = Azul)
                    ) {
                        Text("Reintentar")
                    }
                }
            }
        }

        is PerfilUiState.Success -> {
            val datos = uiState as PerfilUiState.Success

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .background(GrisClaro),
                contentPadding = PaddingValues(bottom = 24.dp)
            ) {
                // Header del perfil
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Azul)
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            // Avatar
                            Box(
                                modifier = Modifier
                                    .size(80.dp)
                                    .clip(CircleShape)
                                    .background(Blanco.copy(alpha = 0.2f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = datos.perfil.nombre
                                        .firstOrNull()?.uppercaseChar()?.toString() ?: "?",
                                    fontSize = 36.sp,
                                    color = Blanco,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Spacer(Modifier.height(12.dp))

                            Text(
                                text = datos.perfil.nombre.ifEmpty { "Sin nombre" },
                                style = MaterialTheme.typography.titleLarge,
                                color = Blanco,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                text = datos.email,
                                style = MaterialTheme.typography.bodySmall,
                                color = Blanco.copy(alpha = 0.8f)
                            )

                            if (!datos.perfil.ubicacion.isNullOrEmpty()) {
                                Spacer(Modifier.height(4.dp))
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Filled.LocationOn,
                                        contentDescription = null,
                                        tint = Blanco.copy(alpha = 0.8f),
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Text(
                                        text = datos.perfil.ubicacion ?: "",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Blanco.copy(alpha = 0.8f)
                                    )
                                }
                            }

                            Spacer(Modifier.height(16.dp))

                            // Botón editar / guardar
                            OutlinedButton(
                                onClick = {
                                    if (modoEdicion) viewModel.guardarPerfil()
                                    else viewModel.toggleModoEdicion()
                                },
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = Blanco
                                ),
                                border = ButtonDefaults.outlinedButtonBorder.copy(
                                    brush = androidx.compose.ui.graphics.SolidColor(
                                        Blanco.copy(alpha = 0.6f)
                                    )
                                )
                            ) {
                                Icon(
                                    imageVector = if (modoEdicion) Icons.Filled.Save
                                    else Icons.Filled.Edit,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(if (modoEdicion) "Guardar" else "Editar perfil")
                            }
                        }
                    }
                }

                // Formulario de edición
                if (modoEdicion) {
                    item {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = Blanco),
                            elevation = CardDefaults.cardElevation(1.dp)
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    "Editar información",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = GrisOscuro
                                )
                                Spacer(Modifier.height(12.dp))

                                OutlinedTextField(
                                    value = nombre,
                                    onValueChange = { viewModel.onNombreChange(it) },
                                    label = { Text("Nombre") },
                                    leadingIcon = {
                                        Icon(Icons.Filled.Person, null, tint = Azul)
                                    },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = Azul,
                                        focusedLabelColor = Azul
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                Spacer(Modifier.height(12.dp))

                                OutlinedTextField(
                                    value = ubicacion,
                                    onValueChange = { viewModel.onUbicacionChange(it) },
                                    label = { Text("Ubicación") },
                                    leadingIcon = {
                                        Icon(Icons.Filled.LocationOn, null, tint = Azul)
                                    },
                                    singleLine = true,
                                    shape = RoundedCornerShape(12.dp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = Azul,
                                        focusedLabelColor = Azul
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                )

                                if (accionState is PerfilAccionState.Error) {
                                    Spacer(Modifier.height(8.dp))
                                    Text(
                                        (accionState as PerfilAccionState.Error).mensaje,
                                        color = Rojo,
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }

                                Spacer(Modifier.height(8.dp))

                                TextButton(
                                    onClick = { viewModel.toggleModoEdicion() },
                                    modifier = Modifier.align(Alignment.End)
                                ) {
                                    Text("Cancelar", color = GrisTexto)
                                }
                            }
                        }
                    }
                }

                // Deportes favoritos
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Blanco),
                        elevation = CardDefaults.cardElevation(1.dp)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    "Mis deportes",
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = GrisOscuro
                                )
                                IconButton(
                                    onClick = { mostrarDialogoDeporte = true },
                                    modifier = Modifier.size(32.dp)
                                ) {
                                    Icon(
                                        Icons.Filled.Add,
                                        contentDescription = "Añadir deporte",
                                        tint = Azul
                                    )
                                }
                            }

                            Spacer(Modifier.height(8.dp))

                            if (datos.deportes.isEmpty()) {
                                Text(
                                    "No has añadido deportes todavía",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = GrisTexto
                                )
                            } else {
                                datos.deportes.forEach { deporte ->
                                    DeporteItem(
                                        deporte = deporte,
                                        onEliminar = { viewModel.eliminarDeporte(deporte.id) }
                                    )
                                    Spacer(Modifier.height(6.dp))
                                }
                            }
                        }
                    }
                }

                // Sección de ajustes / soporte
                item {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Blanco),
                        elevation = CardDefaults.cardElevation(1.dp)
                    ) {
                        Column(modifier = Modifier.padding(8.dp)) {
                            Text(
                                "Soporte y legal",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = GrisOscuro,
                                modifier = Modifier.padding(
                                    horizontal = 8.dp,
                                    vertical = 4.dp
                                )
                            )

                            OpcionPerfil(
                                icono = Icons.Filled.SupportAgent,
                                titulo = "Hablar con soporte",
                                subtitulo = "¿Tienes algún problema?",
                                onClick = { mostrarDialogoSoporte = true }
                            )

                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                color = GrisBorde
                            )

                            OpcionPerfil(
                                icono = Icons.Filled.PrivacyTip,
                                titulo = "Política de privacidad",
                                subtitulo = "Cómo usamos tus datos",
                                onClick = { mostrarDialogoPrivacidad = true }
                            )
                        }
                    }
                }

                // Botón cerrar sesión
                item {
                    Button(
                        onClick = { mostrarDialogoCerrarSesion = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                            .height(50.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = RojoClaro,
                            contentColor = Rojo
                        )
                    ) {
                        Icon(
                            Icons.Filled.Logout,
                            contentDescription = null,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "Cerrar sesión",
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                // Versión de la app
                item {
                    Text(
                        text = "SportApp v1.0 — TFG DAM 2025-2026",
                        style = MaterialTheme.typography.bodySmall,
                        color = GrisTexto,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        textAlign = androidx.compose.ui.text.style.TextAlign.Center
                    )
                }
            }
        }
    }

    // Diálogo añadir deporte
    if (mostrarDialogoDeporte) {
        DialogoAnadirDeporte(
            onConfirmar = { deporte, nivel ->
                viewModel.agregarDeporte(deporte, nivel)
                mostrarDialogoDeporte = false
            },
            onDismiss = { mostrarDialogoDeporte = false }
        )
    }

    // Diálogo cerrar sesión
    if (mostrarDialogoCerrarSesion) {
        AlertDialog(
            onDismissRequest = { mostrarDialogoCerrarSesion = false },
            icon = {
                Icon(Icons.Filled.Logout, contentDescription = null, tint = Rojo)
            },
            title = { Text("Cerrar sesión") },
            text = { Text("¿Seguro que quieres cerrar sesión?") },
            confirmButton = {
                Button(
                    onClick = {
                        mostrarDialogoCerrarSesion = false
                        viewModel.cerrarSesion(onCerrado = onCerrarSesion)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Rojo)
                ) {
                    Text("Cerrar sesión", color = Blanco)
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDialogoCerrarSesion = false }) {
                    Text("Cancelar", color = GrisTexto)
                }
            }
        )
    }

    // Diálogo soporte
    if (mostrarDialogoSoporte) {
        DialogoSoporte(
            onDismiss = { mostrarDialogoSoporte = false }
        )
    }

    // Diálogo política de privacidad
    if (mostrarDialogoPrivacidad) {
        DialogoPrivacidad(
            onDismiss = { mostrarDialogoPrivacidad = false }
        )
    }
}

@Composable
private fun DeporteItem(
    deporte: PerfilDeportivo,
    onEliminar: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(GrisClaro)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = deporte.deporte,
                style = MaterialTheme.typography.bodyMedium,
                color = GrisOscuro,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = deporte.nivel,
                style = MaterialTheme.typography.bodySmall,
                color = Azul
            )
        }
        IconButton(
            onClick = onEliminar,
            modifier = Modifier.size(28.dp)
        ) {
            Icon(
                Icons.Filled.Close,
                contentDescription = "Eliminar",
                tint = GrisTexto,
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@Composable
private fun OpcionPerfil(
    icono: ImageVector,
    titulo: String,
    subtitulo: String,
    onClick: () -> Unit
) {
    TextButton(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(8.dp),
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(AzulContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    icono,
                    contentDescription = null,
                    tint = Azul,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    titulo,
                    style = MaterialTheme.typography.bodyMedium,
                    color = GrisOscuro,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    subtitulo,
                    style = MaterialTheme.typography.bodySmall,
                    color = GrisTexto
                )
            }
            Icon(
                Icons.Filled.ChevronRight,
                contentDescription = null,
                tint = GrisTexto,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun DialogoAnadirDeporte(
    onConfirmar: (deporte: String, nivel: String) -> Unit,
    onDismiss: () -> Unit
) {
    var deporteSeleccionado by remember { mutableStateOf("") }
    var nivelSeleccionado by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Añadir deporte") },
        text = {
            Column {
                Text(
                    "Deporte",
                    style = MaterialTheme.typography.labelMedium,
                    color = GrisTexto
                )
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(deportesOpciones) { dep ->
                        FilterChip(
                            selected = deporteSeleccionado == dep,
                            onClick = { deporteSeleccionado = dep },
                            label = { Text(dep, style = MaterialTheme.typography.labelSmall) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Azul,
                                selectedLabelColor = Blanco
                            )
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))

                Text(
                    "Nivel",
                    style = MaterialTheme.typography.labelMedium,
                    color = GrisTexto
                )
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(nivelesDisponibles) { nivel ->
                        FilterChip(
                            selected = nivelSeleccionado == nivel,
                            onClick = { nivelSeleccionado = nivel },
                            label = {
                                Text(nivel, style = MaterialTheme.typography.labelSmall)
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = Azul,
                                selectedLabelColor = Blanco
                            )
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (deporteSeleccionado.isNotEmpty() && nivelSeleccionado.isNotEmpty()) {
                        onConfirmar(deporteSeleccionado, nivelSeleccionado)
                    }
                },
                enabled = deporteSeleccionado.isNotEmpty() && nivelSeleccionado.isNotEmpty(),
                colors = ButtonDefaults.buttonColors(containerColor = Azul)
            ) {
                Text("Añadir")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = GrisTexto)
            }
        }
    )
}
// ─────────────────────────────────────────────────────────────
// Diálogo: Crear incidencia / Hablar con soporte
// ─────────────────────────────────────────────────────────────
@Composable
private fun DialogoSoporte(
    onDismiss: () -> Unit
) {
    val repository = remember { SoporteRepository() }
    val scope = rememberCoroutineScope()

    var asunto by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    var tipoSeleccionado by remember { mutableStateOf("") }
    var enviado by remember { mutableStateOf(false) }
    var enviando by remember { mutableStateOf(false) }
    var errorEnvio by remember { mutableStateOf<String?>(null) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .wrapContentHeight(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Blanco),
            elevation = CardDefaults.cardElevation(8.dp)
        ) {
            Column(modifier = Modifier.padding(24.dp)) {

                // Cabecera
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(AzulContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Filled.SupportAgent,
                            contentDescription = null,
                            tint = Azul,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Spacer(Modifier.width(12.dp))
                    Column {
                        Text(
                            "Crear incidencia",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = GrisOscuro
                        )
                        Text(
                            "El equipo responderá en menos de 24 h",
                            style = MaterialTheme.typography.bodySmall,
                            color = GrisTexto
                        )
                    }
                }

                Spacer(Modifier.height(20.dp))

                if (!enviado) {
                    // Selector de tipo de incidencia
                    Text(
                        "Tipo de incidencia",
                        style = MaterialTheme.typography.labelMedium,
                        color = GrisTexto
                    )
                    Spacer(Modifier.height(6.dp))
                    val tipos = listOf("Error técnico", "Problema con cuenta", "Sugerencia", "Otro")
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(tipos) { tipo ->
                            FilterChip(
                                selected = tipoSeleccionado == tipo,
                                onClick = { tipoSeleccionado = tipo },
                                label = {
                                    Text(tipo, style = MaterialTheme.typography.labelSmall)
                                },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = Azul,
                                    selectedLabelColor = Blanco
                                )
                            )
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    // Campo asunto
                    OutlinedTextField(
                        value = asunto,
                        onValueChange = { asunto = it; errorEnvio = null },
                        label = { Text("Asunto") },
                        leadingIcon = {
                            Icon(Icons.Filled.Title, null, tint = Azul)
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Azul,
                            focusedLabelColor = Azul
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    Spacer(Modifier.height(10.dp))

                    // Campo descripción
                    OutlinedTextField(
                        value = descripcion,
                        onValueChange = { descripcion = it; errorEnvio = null },
                        label = { Text("Descripción del problema") },
                        leadingIcon = {
                            Icon(Icons.Filled.Description, null, tint = Azul)
                        },
                        minLines = 3,
                        maxLines = 5,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Azul,
                            focusedLabelColor = Azul
                        ),
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Error de envío
                    if (errorEnvio != null) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            errorEnvio!!,
                            color = Rojo,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    Spacer(Modifier.height(20.dp))

                    // Botones
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        TextButton(onClick = onDismiss, enabled = !enviando) {
                            Text("Cancelar", color = GrisTexto)
                        }
                        Spacer(Modifier.width(8.dp))
                        Button(
                            onClick = {
                                val tipo = tipoSeleccionado.ifEmpty { "General" }
                                scope.launch {
                                    enviando = true
                                    errorEnvio = null
                                    try {
                                        repository.enviarIncidencia(tipo, asunto, descripcion)
                                        enviado = true
                                    } catch (e: Exception) {
                                        errorEnvio = "Error al enviar. Inténtalo de nuevo."
                                    } finally {
                                        enviando = false
                                    }
                                }
                            },
                            enabled = asunto.isNotBlank() && descripcion.isNotBlank() && !enviando,
                            colors = ButtonDefaults.buttonColors(containerColor = Azul),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            if (enviando) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(16.dp),
                                    color = Blanco,
                                    strokeWidth = 2.dp
                                )
                            } else {
                                Icon(Icons.Filled.Send, null, modifier = Modifier.size(16.dp))
                            }
                            Spacer(Modifier.width(6.dp))
                            Text(if (enviando) "Enviando..." else "Enviar incidencia")
                        }
                    }
                } else {
                    // Estado de éxito
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Filled.CheckCircle,
                            contentDescription = null,
                            tint = Azul,
                            modifier = Modifier.size(56.dp)
                        )
                        Spacer(Modifier.height(12.dp))
                        Text(
                            "¡Incidencia enviada!",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = GrisOscuro
                        )
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Hemos recibido tu consulta. El equipo de soporte\nrevisará tu incidencia y te contactará pronto.",
                            style = MaterialTheme.typography.bodySmall,
                            color = GrisTexto,
                            textAlign = TextAlign.Center
                        )
                        Spacer(Modifier.height(20.dp))
                        Button(
                            onClick = onDismiss,
                            colors = ButtonDefaults.buttonColors(containerColor = Azul),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text("Cerrar")
                        }
                    }
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────────
// Diálogo: Política de privacidad y términos y condiciones
// ─────────────────────────────────────────────────────────────
@Composable
private fun DialogoPrivacidad(
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Card(
            modifier = Modifier
                .fillMaxWidth(0.95f)
                .fillMaxHeight(0.85f),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Blanco),
            elevation = CardDefaults.cardElevation(8.dp)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {

                // Cabecera fija
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Azul)
                        .padding(horizontal = 20.dp, vertical = 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Filled.PrivacyTip,
                        contentDescription = null,
                        tint = Blanco,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "Política de privacidad",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = Blanco
                        )
                        Text(
                            "Última actualización: mayo 2025",
                            style = MaterialTheme.typography.bodySmall,
                            color = Blanco.copy(alpha = 0.8f)
                        )
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(Icons.Filled.Close, null, tint = Blanco)
                    }
                }

                // Contenido scrollable
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .verticalScroll(rememberScrollState())
                        .padding(20.dp)
                ) {

                    SeccionPrivacidad(
                        titulo = "1. Responsable del tratamiento",
                        contenido = "SportApp es la aplicación desarrollada como Trabajo de Fin de Grado (TFG) del ciclo formativo de Desarrollo de Aplicaciones Multiplataforma (DAM). El responsable del tratamiento de los datos personales recopilados a través de esta aplicación es el autor del proyecto, en adelante denominado «el Responsable»."
                    )

                    SeccionPrivacidad(
                        titulo = "2. Datos que recopilamos",
                        contenido = "Al utilizar SportApp podemos recopilar los siguientes datos personales:\n\n• Información de registro: nombre, dirección de correo electrónico y contraseña cifrada.\n• Información de perfil: ubicación, deportes favoritos y nivel deportivo.\n• Datos de actividad: eventos creados, participaciones, chats y misiones completadas.\n• Datos técnicos: dirección IP, tipo de dispositivo, sistema operativo y versión de la aplicación."
                    )

                    SeccionPrivacidad(
                        titulo = "3. Finalidad del tratamiento",
                        contenido = "Los datos recogidos se utilizan exclusivamente para:\n\n• Gestionar el registro e inicio de sesión en la aplicación.\n• Mostrar y personalizar el perfil deportivo del usuario.\n• Facilitar la búsqueda y participación en actividades deportivas.\n• Posibilitar la comunicación entre usuarios mediante el sistema de chat.\n• Enviar notificaciones relacionadas con la actividad del usuario.\n• Mejorar el rendimiento y la experiencia de uso de la aplicación."
                    )

                    SeccionPrivacidad(
                        titulo = "4. Base legal del tratamiento",
                        contenido = "El tratamiento de sus datos personales se basa en el consentimiento expreso otorgado en el momento del registro en la aplicación, de conformidad con el Reglamento General de Protección de Datos (RGPD) de la Unión Europea y la Ley Orgánica 3/2018 de Protección de Datos Personales y garantía de los derechos digitales (LOPDGDD)."
                    )

                    SeccionPrivacidad(
                        titulo = "5. Conservación de los datos",
                        contenido = "Los datos personales se conservarán mientras el usuario mantenga su cuenta activa en la aplicación. Una vez que el usuario solicite la eliminación de su cuenta, los datos serán suprimidos en un plazo máximo de 30 días naturales, salvo que exista obligación legal de conservarlos durante un período superior."
                    )

                    SeccionPrivacidad(
                        titulo = "6. Comunicación de datos a terceros",
                        contenido = "SportApp utiliza Supabase como proveedor de infraestructura en la nube para el almacenamiento seguro de los datos. Dicho proveedor actúa como encargado del tratamiento y está sujeto a las mismas garantías de protección de datos. No se cederán datos a terceros con fines comerciales ni publicitarios sin el consentimiento expreso del usuario."
                    )

                    SeccionPrivacidad(
                        titulo = "7. Derechos del usuario",
                        contenido = "El usuario tiene derecho a:\n\n• Acceso: obtener confirmación de si se están tratando sus datos.\n• Rectificación: solicitar la corrección de datos inexactos o incompletos.\n• Supresión: solicitar la eliminación de sus datos personales.\n• Limitación: solicitar la restricción del tratamiento en determinadas circunstancias.\n• Portabilidad: recibir sus datos en un formato estructurado y de uso común.\n• Oposición: oponerse al tratamiento de sus datos en cualquier momento.\n\nPara ejercer cualquiera de estos derechos, el usuario puede hacerlo a través de la opción «Hablar con soporte» disponible en esta misma pantalla."
                    )

                    SeccionPrivacidad(
                        titulo = "8. Seguridad de los datos",
                        contenido = "SportApp implementa medidas técnicas y organizativas adecuadas para garantizar la seguridad de los datos personales, incluyendo el cifrado de contraseñas, comunicaciones mediante HTTPS y acceso restringido a la base de datos. No obstante, ningún sistema de transmisión por Internet es completamente seguro, por lo que no podemos garantizar la seguridad absoluta de la información."
                    )

                    SeccionPrivacidad(
                        titulo = "9. Menores de edad",
                        contenido = "SportApp no está dirigida a menores de 14 años. Si tienes conocimiento de que un menor ha proporcionado datos personales sin consentimiento parental, te pedimos que lo notifiques a través del canal de soporte para proceder a su eliminación inmediata."
                    )

                    SeccionPrivacidad(
                        titulo = "10. Modificaciones de la política",
                        contenido = "Nos reservamos el derecho de modificar esta Política de Privacidad para adaptarla a cambios legislativos o mejoras en el servicio. Cualquier modificación relevante será notificada al usuario a través de la aplicación con al menos 15 días de antelación a su entrada en vigor."
                    )

                    Spacer(Modifier.height(8.dp))

                    HorizontalDivider(color = GrisBorde)

                    Spacer(Modifier.height(12.dp))

                    Text(
                        "SportApp v1.0 — TFG DAM 2025-2026\nVersión del documento: 1.0",
                        style = MaterialTheme.typography.bodySmall,
                        color = GrisTexto,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                // Botón cerrar fijo al fondo
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp, vertical = 12.dp)
                ) {
                    Button(
                        onClick = onDismiss,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Azul),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Entendido")
                    }
                }
            }
        }
    }
}

@Composable
private fun SeccionPrivacidad(titulo: String, contenido: String) {
    Column(modifier = Modifier.padding(bottom = 16.dp)) {
        Text(
            text = titulo,
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = GrisOscuro
        )
        Spacer(Modifier.height(6.dp))
        Text(
            text = contenido,
            style = MaterialTheme.typography.bodySmall,
            color = GrisTexto,
            lineHeight = 18.sp
        )
    }
}