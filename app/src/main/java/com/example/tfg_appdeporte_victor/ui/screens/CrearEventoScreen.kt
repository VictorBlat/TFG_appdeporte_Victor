package com.example.tfg_appdeporte_victor.ui.screens

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.tfg_appdeporte_victor.ui.theme.*
import com.example.tfg_appdeporte_victor.viewmodel.CrearEventoUiState
import com.example.tfg_appdeporte_victor.viewmodel.CrearEventoViewModel
import org.osmdroid.config.Configuration
import org.osmdroid.events.MapEventsReceiver
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.MapEventsOverlay
import org.osmdroid.views.overlay.Marker
import java.util.Calendar

val deportesOpciones = listOf(
    "Fútbol", "Baloncesto", "Tenis", "Pádel",
    "Running", "Ciclismo", "Natación", "Voleibol", "Otro"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CrearEventoScreen(
    onEventoCreado: () -> Unit = {},
    viewModel: CrearEventoViewModel = viewModel()
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val titulo by viewModel.titulo.collectAsStateWithLifecycle()
    val deporte by viewModel.deporte.collectAsStateWithLifecycle()
    val descripcion by viewModel.descripcion.collectAsStateWithLifecycle()
    val fecha by viewModel.fecha.collectAsStateWithLifecycle()
    val hora by viewModel.hora.collectAsStateWithLifecycle()
    val maxParticipantes by viewModel.maxParticipantes.collectAsStateWithLifecycle()
    val ubicacion by viewModel.ubicacionSeleccionada.collectAsStateWithLifecycle()
    val formularioValido by viewModel.formularioValido.collectAsStateWithLifecycle()

    LaunchedEffect(uiState) {
        if (uiState is CrearEventoUiState.Success) {
            viewModel.resetState()
            onEventoCreado()
        }
    }

    val calendar = Calendar.getInstance()

    val datePickerDialog = DatePickerDialog(
        context,
        { _, year, month, day ->
            viewModel.onFechaChange("%04d-%02d-%02d".format(year, month + 1, day))
        },
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
    )

    val timePickerDialog = TimePickerDialog(
        context,
        { _, hour, minute ->
            viewModel.onHoraChange("%02d:%02d".format(hour, minute))
        },
        calendar.get(Calendar.HOUR_OF_DAY),
        calendar.get(Calendar.MINUTE),
        true
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(GrisClaro)
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Spacer(Modifier.height(4.dp))


        SeccionCard(titulo = "Información del evento") {

            OutlinedTextField(
                value = titulo,
                onValueChange = { viewModel.onTituloChange(it) },
                label = { Text("Título del evento") },
                leadingIcon = {
                    Icon(Icons.Filled.SportsSoccer, null, tint = Azul)
                },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = campoColores(),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(12.dp))

            Text(
                text = "Deporte",
                style = MaterialTheme.typography.labelMedium,
                color = GrisTexto
            )
            Spacer(Modifier.height(6.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(deportesOpciones) { dep ->
                    FilterChip(
                        selected = deporte == dep,
                        onClick = { viewModel.onDeporteChange(dep) },
                        label = { Text(dep) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = Azul,
                            selectedLabelColor = Blanco
                        )
                    )
                }
            }

            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = descripcion,
                onValueChange = { viewModel.onDescripcionChange(it) },
                label = { Text("Descripción (opcional)") },
                leadingIcon = {
                    Icon(Icons.Filled.Description, null, tint = Azul)
                },
                minLines = 2,
                maxLines = 4,
                shape = RoundedCornerShape(12.dp),
                colors = campoColores(),
                modifier = Modifier.fillMaxWidth()
            )
        }


        SeccionCard(titulo = "Cuándo y cuántos") {

            OutlinedTextField(
                value = fecha,
                onValueChange = {},
                label = { Text("Fecha") },
                leadingIcon = {
                    Icon(Icons.Filled.CalendarMonth, null, tint = Azul)
                },
                trailingIcon = {
                    IconButton(onClick = { datePickerDialog.show() }) {
                        Icon(Icons.Filled.EditCalendar, null, tint = Azul)
                    }
                },
                readOnly = true,
                placeholder = { Text("Selecciona una fecha") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = campoColores(),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = hora,
                onValueChange = {},
                label = { Text("Hora") },
                leadingIcon = {
                    Icon(Icons.Filled.Schedule, null, tint = Azul)
                },
                trailingIcon = {
                    IconButton(onClick = { timePickerDialog.show() }) {
                        Icon(Icons.Filled.EditCalendar, null, tint = Azul)
                    }
                },
                readOnly = true,
                placeholder = { Text("Selecciona la hora") },
                singleLine = true,
                shape = RoundedCornerShape(12.dp),
                colors = campoColores(),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(12.dp))

            OutlinedTextField(
                value = maxParticipantes,
                onValueChange = { viewModel.onMaxParticipantesChange(it) },
                label = { Text("Máximo de participantes") },
                leadingIcon = {
                    Icon(Icons.Filled.People, null, tint = Azul)
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                shape = RoundedCornerShape(12.dp),
                colors = campoColores(),
                modifier = Modifier.fillMaxWidth()
            )
        }


        SeccionCard(titulo = "Ubicación — toca el mapa para marcar") {

            if (ubicacion != null) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(AzulContainer)
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Filled.LocationOn,
                        contentDescription = null,
                        tint = Azul,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = ubicacion!!.direccion,
                        style = MaterialTheme.typography.bodySmall,
                        color = AzulOscuro
                    )
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(GrisBorde)
                        .padding(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Filled.TouchApp,
                        contentDescription = null,
                        tint = GrisTexto,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Toca en el mapa para seleccionar la ubicación",
                        style = MaterialTheme.typography.bodySmall,
                        color = GrisTexto
                    )
                }
            }

            Spacer(Modifier.height(8.dp))

            MapaSeleccionUbicacion(
                latitudMarcador = ubicacion?.latitud,
                longitudMarcador = ubicacion?.longitud,
                onUbicacionSeleccionada = { lat, lon ->
                    viewModel.onUbicacionSeleccionada(lat, lon)
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .border(1.dp, GrisBorde, RoundedCornerShape(12.dp))
            )
        }


        if (uiState is CrearEventoUiState.Error) {
            Text(
                text = (uiState as CrearEventoUiState.Error).mensaje,
                color = Rojo,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }


        Button(
            onClick = { viewModel.crearEvento() },
            enabled = formularioValido && uiState !is CrearEventoUiState.Loading,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .padding(horizontal = 16.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Azul)
        ) {
            if (uiState is CrearEventoUiState.Loading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(22.dp),
                    color = Blanco,
                    strokeWidth = 2.dp
                )
            } else {
                Icon(Icons.Filled.Add, contentDescription = null)
                Spacer(Modifier.width(8.dp))
                Text(
                    "Crear evento",
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        Spacer(Modifier.height(8.dp))
    }
}

@Composable
private fun MapaSeleccionUbicacion(
    latitudMarcador: Double?,
    longitudMarcador: Double?,
    onUbicacionSeleccionada: (Double, Double) -> Unit,
    modifier: Modifier = Modifier
) {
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

            val receptor = object : MapEventsReceiver {
                override fun singleTapConfirmedHelper(p: GeoPoint): Boolean {
                    onUbicacionSeleccionada(p.latitude, p.longitude)
                    return true
                }
                override fun longPressHelper(p: GeoPoint) = false
            }
            mapView.overlays.add(MapEventsOverlay(receptor))

            if (latitudMarcador != null && longitudMarcador != null) {
                val marker = Marker(mapView).apply {
                    position = GeoPoint(latitudMarcador, longitudMarcador)
                    title = "Ubicación del evento"
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                }
                mapView.overlays.add(marker)
                mapView.controller.animateTo(GeoPoint(latitudMarcador, longitudMarcador))
            }

            mapView.invalidate()
        },
        modifier = modifier
    )
}

@Composable
private fun SeccionCard(
    titulo: String,
    contenido: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Blanco),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = titulo,
                style = MaterialTheme.typography.titleSmall,
                color = GrisOscuro,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(12.dp))
            contenido()
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun campoColores() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = Azul,
    focusedLabelColor = Azul
)