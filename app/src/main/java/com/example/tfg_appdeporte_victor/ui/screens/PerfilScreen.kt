package com.example.tfg_appdeporte_victor.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.tfg_appdeporte_victor.model.PerfilDeportivo
import com.example.tfg_appdeporte_victor.ui.theme.*
import com.example.tfg_appdeporte_victor.viewmodel.PerfilAccionState
import com.example.tfg_appdeporte_victor.viewmodel.PerfilUiState
import com.example.tfg_appdeporte_victor.viewmodel.PerfilViewModel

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
                                onClick = { /* Abrirá formulario de soporte */ }
                            )

                            HorizontalDivider(
                                modifier = Modifier.padding(horizontal = 16.dp),
                                color = GrisBorde
                            )

                            OpcionPerfil(
                                icono = Icons.Filled.PrivacyTip,
                                titulo = "Política de privacidad",
                                subtitulo = "Cómo usamos tus datos",
                                onClick = { /* Abrirá política de privacidad */ }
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