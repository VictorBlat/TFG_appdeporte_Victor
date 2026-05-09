package com.example.tfg_appdeporte_victor.ui.screens

import android.content.Context
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.tfg_appdeporte_victor.model.EventoActividad
import com.example.tfg_appdeporte_victor.ui.theme.*
import com.example.tfg_appdeporte_victor.viewmodel.ActividadesUiState
import com.example.tfg_appdeporte_victor.viewmodel.ActividadesViewModel
import com.example.tfg_appdeporte_victor.viewmodel.FiltroActividad
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker

val deportesDisponibles = listOf(
    "Todos", "Fútbol", "Baloncesto", "Tenis",
    "Pádel", "Running", "Ciclismo", "Natación"
)

@Composable
fun ActividadesScreen(
    viewModel: ActividadesViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val filtroActual by viewModel.filtroActual.collectAsStateWithLifecycle()
    val mostrarMapa by viewModel.mostrarMapa.collectAsStateWithLifecycle()

    var textoBusquedaUbicacion by remember { mutableStateOf("") }
    var mostrarDialogoFecha by remember { mutableStateOf(false) }
    var fechaSeleccionada by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(GrisClaro)
    ) {

        OutlinedTextField(
            value = textoBusquedaUbicacion,
            onValueChange = {
                textoBusquedaUbicacion = it
                viewModel.aplicarFiltroPorUbicacion(it)
            },
            placeholder = { Text("Buscar por ubicación...") },
            leadingIcon = {
                Icon(Icons.Filled.Search, contentDescription = null, tint = Azul)
            },
            trailingIcon = {
                if (textoBusquedaUbicacion.isNotEmpty()) {
                    IconButton(onClick = {
                        textoBusquedaUbicacion = ""
                        viewModel.limpiarFiltros()
                    }) {
                        Icon(Icons.Filled.Close, contentDescription = "Limpiar")
                    }
                }
            },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = Azul,
                focusedLabelColor = Azul
            ),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp)
        )


        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(horizontal = 16.dp),
            modifier = Modifier.padding(bottom = 8.dp)
        ) {
            items(deportesDisponibles) { deporte ->
                val seleccionado = (deporte == "Todos" && filtroActual is FiltroActividad.Ninguno) ||
                        (filtroActual is FiltroActividad.PorDeporte &&
                                (filtroActual as FiltroActividad.PorDeporte).deporte == deporte)
                FilterChip(
                    selected = seleccionado,
                    onClick = { viewModel.aplicarFiltroPorDeporte(deporte) },
                    label = { Text(deporte) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = Azul,
                        selectedLabelColor = Blanco
                    )
                )
            }
        }


        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = { mostrarDialogoFecha = true },
                shape = RoundedCornerShape(8.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Icon(
                    Icons.Filled.CalendarMonth,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp),
                    tint = Azul
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    text = if (fechaSeleccionada.isEmpty()) "Fecha" else fechaSeleccionada,
                    style = MaterialTheme.typography.labelMedium,
                    color = Azul
                )
            }


            Row {
                IconButton(onClick = { if (mostrarMapa) viewModel.toggleVista() }) {
                    Icon(
                        Icons.Filled.List,
                        contentDescription = "Vista lista",
                        tint = if (!mostrarMapa) Azul else GrisTexto
                    )
                }
                IconButton(onClick = { if (!mostrarMapa) viewModel.toggleVista() }) {
                    Icon(
                        Icons.Filled.Map,
                        contentDescription = "Vista mapa",
                        tint = if (mostrarMapa) Azul else GrisTexto
                    )
                }
            }
        }


        if (filtroActual !is FiltroActividad.Ninguno) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 2.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Filtros activos",
                    style = MaterialTheme.typography.labelSmall,
                    color = Azul
                )
                Spacer(Modifier.width(8.dp))
                TextButton(
                    onClick = {
                        viewModel.limpiarFiltros()
                        textoBusquedaUbicacion = ""
                        fechaSeleccionada = ""
                    },
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text(
                        "Limpiar",
                        style = MaterialTheme.typography.labelSmall,
                        color = Azul
                    )
                }
            }
        }

        // Contenido principal
        when (uiState) {
            is ActividadesUiState.Loading -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Azul)
                }
            }

            is ActividadesUiState.Error -> {
                val error = uiState as ActividadesUiState.Error
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(error.mensaje, color = Rojo)
                        Spacer(Modifier.height(8.dp))
                        Button(
                            onClick = { viewModel.cargarEventos() },
                            colors = ButtonDefaults.buttonColors(containerColor = Azul)
                        ) {
                            Text("Reintentar")
                        }
                    }
                }
            }

            is ActividadesUiState.Success -> {
                val eventos = (uiState as ActividadesUiState.Success).eventos

                if (eventos.isEmpty()) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("🏃", style = MaterialTheme.typography.displayMedium)
                            Spacer(Modifier.height(8.dp))
                            Text(
                                "No hay eventos disponibles",
                                style = MaterialTheme.typography.titleMedium,
                                color = GrisOscuro
                            )
                            Text(
                                "Prueba con otros filtros",
                                style = MaterialTheme.typography.bodySmall,
                                color = GrisTexto
                            )
                        }
                    }
                } else if (mostrarMapa) {
                    MapaOSM(eventos = eventos)
                } else {
                    ListaActividades(eventos = eventos)
                }
            }
        }
    }

    // Diálogo fecha
    if (mostrarDialogoFecha) {
        AlertDialog(
            onDismissRequest = { mostrarDialogoFecha = false },
            title = { Text("Filtrar por fecha") },
            text = {
                OutlinedTextField(
                    value = fechaSeleccionada,
                    onValueChange = { fechaSeleccionada = it },
                    label = { Text("Fecha (YYYY-MM-DD)") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Azul,
                        focusedLabelColor = Azul
                    )
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.aplicarFiltroPorFecha(fechaSeleccionada)
                    mostrarDialogoFecha = false
                }) {
                    Text("Aplicar", color = Azul)
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    fechaSeleccionada = ""
                    mostrarDialogoFecha = false
                }) {
                    Text("Cancelar", color = GrisTexto)
                }
            }
        )
    }
}

@Composable
private fun ListaActividades(eventos: List<EventoActividad>) {
    LazyColumn(
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        items(eventos, key = { it.id }) { evento ->
            EventoActividadCard(evento = evento)
        }
    }
}

@Composable
private fun MapaOSM(eventos: List<EventoActividad>) {
    val context = LocalContext.current


    LaunchedEffect(Unit) {
        Configuration.getInstance().userAgentValue = context.packageName
    }

    AndroidView(
        factory = { ctx ->
            MapView(ctx).apply {
                setTileSource(TileSourceFactory.MAPNIK)
                setMultiTouchControls(true)
                controller.setZoom(13.0)

                controller.setCenter(GeoPoint(39.4699, -0.3763))
            }
        },
        update = { mapView ->
            mapView.overlays.clear()
            eventos.forEach { evento ->
                if (evento.latitud != 0.0 && evento.longitud != 0.0) {
                    val marker = Marker(mapView).apply {
                        position = GeoPoint(evento.latitud, evento.longitud)
                        title = evento.titulo
                        snippet = "${evento.deporte} · ${evento.ubicacion}"
                        setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                    }
                    mapView.overlays.add(marker)
                }
            }
            mapView.invalidate()
        },
        modifier = Modifier.fillMaxSize()
    )
}

@Composable
private fun EventoActividadCard(evento: EventoActividad) {
    val ocupacion = if (evento.maxParticipantes > 0) {
        evento.participantes.toFloat() / evento.maxParticipantes.toFloat()
    } else 0f

    val lleno = evento.participantes >= evento.maxParticipantes

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Blanco),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(AzulContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = evento.emoji.ifEmpty { "🏃" },
                            style = MaterialTheme.typography.titleMedium
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            text = evento.titulo,
                            style = MaterialTheme.typography.titleSmall,
                            color = GrisOscuro
                        )
                        Text(
                            text = evento.deporte,
                            style = MaterialTheme.typography.bodySmall,
                            color = Azul,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }


                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = if (lleno) RojoClaro else AzulContainer
                ) {
                    Text(
                        text = if (lleno) "Lleno" else "${evento.participantes}/${evento.maxParticipantes}",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall,
                        color = if (lleno) Rojo else Azul,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(Modifier.height(12.dp))


            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Filled.CalendarMonth,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                        tint = GrisTexto
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = evento.fecha.ifEmpty { "Sin fecha" },
                        style = MaterialTheme.typography.bodySmall,
                        color = GrisTexto
                    )
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Filled.LocationOn,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                        tint = GrisTexto
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = evento.ubicacion.ifEmpty { "Sin ubicación" },
                        style = MaterialTheme.typography.bodySmall,
                        color = GrisTexto
                    )
                }
            }

            Spacer(Modifier.height(10.dp))


            LinearProgressIndicator(
                progress = { ocupacion.coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(RoundedCornerShape(50)),
                color = if (lleno) Rojo else Azul,
                trackColor = GrisBorde
            )

            Spacer(Modifier.height(12.dp))


            Button(
                onClick = { },
                enabled = !lleno,
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Azul,
                    disabledContainerColor = GrisBorde
                )
            ) {
                Text(
                    text = if (lleno) "Evento completo" else "Unirse al evento",
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
}