package com.example.tfg_appdeporte_victor.ui.screens

import android.app.DatePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.tfg_appdeporte_victor.model.EventoActividad
import com.example.tfg_appdeporte_victor.ui.theme.*
import com.example.tfg_appdeporte_victor.viewmodel.ActividadesUiState
import com.example.tfg_appdeporte_victor.viewmodel.ActividadesViewModel
import com.example.tfg_appdeporte_victor.viewmodel.FiltroActividad
import androidx.compose.ui.window.Dialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import kotlinx.coroutines.launch
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker
import java.util.Calendar

// Colores por deporte
fun colorParaDeporte(deporte: String): Color {
    return when (deporte.lowercase().trim()) {
        "fútbol", "futbol" -> Color(0xFF22C55E)
        "baloncesto", "basket" -> Color(0xFFED7D2A)
        "tenis" -> Color(0xFFEAB308)
        "pádel", "padel" -> Color(0xFF4475B2)
        "running", "correr" -> Color(0xFFE2257D)
        "ciclismo", "bici" -> Color(0xFF8B5CF6)
        "natación", "natacion" -> Color(0xFF06B6D4)
        "voleibol" -> Color(0xFFEF4444)
        else -> Color(0xFF6DB467)
    }
}

fun emojiParaDeporte(deporte: String): String {
    return when (deporte.lowercase().trim()) {
        "fútbol", "futbol" -> "⚽"
        "baloncesto", "basket" -> "🏀"
        "tenis" -> "🎾"
        "pádel", "padel" -> "🏓"
        "running", "correr" -> "🏃"
        "ciclismo", "bici" -> "🚴"
        "natación", "natacion" -> "🏊"
        "voleibol" -> "🏐"
        else -> "🏃"
    }
}

val deportesDisponibles = listOf(
    "Todos", "Fútbol", "Baloncesto", "Tenis",
    "Pádel", "Running", "Ciclismo", "Natación", "Voleibol"
)

val opcionesParticipantes = listOf(
    "Cualquiera" to 9999,
    "Hasta 5" to 5,
    "Hasta 10" to 10,
    "Hasta 15" to 15,
    "Hasta 20" to 20
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ActividadesScreen(
    deporteInicial: String = "",
    viewModel: ActividadesViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val filtroActual by viewModel.filtroActual.collectAsStateWithLifecycle()
    val mostrarMapa by viewModel.mostrarMapa.collectAsStateWithLifecycle()
    val mensajeAccion by viewModel.mensajeAccion.collectAsStateWithLifecycle()
    val cargandoAccion by viewModel.cargandoAccion.collectAsStateWithLifecycle()

    var textoBusquedaUbicacion by remember { mutableStateOf("") }
    var mostrarDialogoFecha by remember { mutableStateOf(false) }
    var fechaSeleccionada by remember { mutableStateOf("") }
    var mostrarFiltroParticipantes by remember { mutableStateOf(false) }
    var eventoSeleccionado by remember { mutableStateOf<EventoActividad?>(null) }
    var mostrarMenuFiltro by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // Mostrar snackbar cuando hay un mensaje de acción
    LaunchedEffect(mensajeAccion) {
        mensajeAccion?.let { mensaje ->
            scope.launch {
                snackbarHostState.showSnackbar(
                    message = mensaje,
                    duration = SnackbarDuration.Short
                )
                viewModel.limpiarMensaje()
            }
        }
    }

    // Aplicar filtro inicial si viene de HomeScreen
    LaunchedEffect(deporteInicial) {
        if (deporteInicial.isNotEmpty()) {
            viewModel.aplicarFiltroPorDeporte(deporteInicial)
        }
    }

    // Sheet de detalle del evento
    if (eventoSeleccionado != null) {
        DetalleEventoSheet(
            evento = eventoSeleccionado!!,
            yaUnido = if (uiState is ActividadesUiState.Success)
                eventoSeleccionado!!.id in (uiState as ActividadesUiState.Success).eventosUnidos
            else false,
            cargando = cargandoAccion == eventoSeleccionado!!.id,
            onUnirse = {
                viewModel.unirseEvento(eventoSeleccionado!!.id)
                eventoSeleccionado = null
            },
            onSalir = {
                viewModel.salirEvento(eventoSeleccionado!!.id)
                eventoSeleccionado = null
            },
            onCerrar = { eventoSeleccionado = null }
        )
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = GrisClaro
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(GrisClaro)
        ) {
            // Barra de búsqueda por ubicación
            OutlinedTextField(
                value = textoBusquedaUbicacion,
                onValueChange = {
                    textoBusquedaUbicacion = it
                    viewModel.aplicarFiltroPorUbicacion(it)
                },
                placeholder = { Text("Buscar por ubicación...") },
                leadingIcon = {
                    Box {
                        IconButton(onClick = { mostrarMenuFiltro = true }) {
                            Icon(Icons.Filled.Search, contentDescription = "Filtros rápidos", tint = Azul)
                        }
                        DropdownMenu(
                            expanded = mostrarMenuFiltro,
                            onDismissRequest = { mostrarMenuFiltro = false }
                        ) {
                            Text(
                                "  Filtrar por personas",
                                style = MaterialTheme.typography.labelSmall,
                                color = GrisTexto,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                            )
                            opcionesParticipantes.forEach { (etiqueta, valor) ->
                                val sel = (valor == 9999 && filtroActual is FiltroActividad.Ninguno) ||
                                        (filtroActual is FiltroActividad.PorMaxParticipantes &&
                                                (filtroActual as FiltroActividad.PorMaxParticipantes).max == valor)
                                DropdownMenuItem(
                                    text = {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Filled.People, null,
                                                modifier = Modifier.size(14.dp),
                                                tint = if (sel) Azul else GrisTexto)
                                            Spacer(Modifier.width(6.dp))
                                            Text(etiqueta,
                                                color = if (sel) Azul else GrisOscuro,
                                                fontWeight = if (sel) FontWeight.SemiBold else FontWeight.Normal)
                                            if (sel) {
                                                Spacer(Modifier.width(6.dp))
                                                Icon(Icons.Filled.Check, null,
                                                    modifier = Modifier.size(12.dp), tint = Azul)
                                            }
                                        }
                                    },
                                    onClick = {
                                        if (valor == 9999) viewModel.limpiarFiltros()
                                        else viewModel.aplicarFiltroPorParticipantes(valor)
                                        mostrarMenuFiltro = false
                                    }
                                )
                            }
                        }
                    }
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

            // Filtros por deporte
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(horizontal = 16.dp),
                modifier = Modifier.padding(bottom = 8.dp)
            ) {
                items(deportesDisponibles) { deporte ->
                    val seleccionado = (deporte == "Todos" && filtroActual is FiltroActividad.Ninguno) ||
                            (filtroActual is FiltroActividad.PorDeporte &&
                                    (filtroActual as FiltroActividad.PorDeporte).deporte == deporte)

                    val colorDeporte = if (deporte == "Todos") Azul
                    else colorParaDeporte(deporte)

                    FilterChip(
                        selected = seleccionado,
                        onClick = { viewModel.aplicarFiltroPorDeporte(deporte) },
                        label = { Text(deporte) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = colorDeporte,
                            selectedLabelColor = Blanco,
                            containerColor = colorDeporte.copy(alpha = 0.1f),
                            labelColor = colorDeporte
                        )
                    )
                }
            }

            // Fila: fecha + filtro participantes + toggle vista
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 4.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    // Filtro fecha
                    OutlinedButton(
                        onClick = { mostrarDialogoFecha = true },
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            Icons.Filled.CalendarMonth,
                            null,
                            modifier = Modifier.size(14.dp),
                            tint = Azul
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            if (fechaSeleccionada.isEmpty()) "Fecha" else fechaSeleccionada,
                            style = MaterialTheme.typography.labelSmall,
                            color = Azul
                        )
                    }

                    // Filtro participantes
                    OutlinedButton(
                        onClick = { mostrarFiltroParticipantes = true },
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = if (filtroActual is FiltroActividad.PorMaxParticipantes)
                                Magenta else Azul
                        )
                    ) {
                        Icon(
                            Icons.Filled.People,
                            null,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = if (filtroActual is FiltroActividad.PorMaxParticipantes)
                                "Hasta ${(filtroActual as FiltroActividad.PorMaxParticipantes).max}"
                            else "Personas",
                            style = MaterialTheme.typography.labelSmall
                        )
                    }
                }

                // Toggle Lista / Mapa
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

            // Indicador filtros activos
            if (filtroActual !is FiltroActividad.Ninguno) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        "Filtros activos",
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
                        Text("Limpiar", style = MaterialTheme.typography.labelSmall, color = Magenta)
                    }
                }
            }

            // Contenido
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
                            ) { Text("Reintentar") }
                        }
                    }
                }
                is ActividadesUiState.Success -> {
                    val datos = uiState as ActividadesUiState.Success

                    if (datos.eventos.isEmpty()) {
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
                        MapaOSM(eventos = datos.eventos)
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(datos.eventos, key = { it.id }) { evento ->
                                EventoActividadCard(
                                    evento = evento,
                                    yaUnido = evento.id in datos.eventosUnidos,
                                    cargando = cargandoAccion == evento.id,
                                    onUnirse = { viewModel.unirseEvento(evento.id) },
                                    onSalir = { viewModel.salirEvento(evento.id) },
                                    onVerDetalle = { eventoSeleccionado = evento }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Diálogo filtro por participantes
    if (mostrarFiltroParticipantes) {
        AlertDialog(
            onDismissRequest = { mostrarFiltroParticipantes = false },
            title = {
                Text(
                    "Filtrar por personas",
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    opcionesParticipantes.forEach { (etiqueta, valor) ->
                        val seleccionado = (valor == 9999 && filtroActual is FiltroActividad.Ninguno) ||
                                (filtroActual is FiltroActividad.PorMaxParticipantes &&
                                        (filtroActual as FiltroActividad.PorMaxParticipantes).max == valor)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (seleccionado) AzulContainer else GrisClaro)
                                .clickable {
                                    if (valor == 9999) viewModel.limpiarFiltros()
                                    else viewModel.aplicarFiltroPorParticipantes(valor)
                                    mostrarFiltroParticipantes = false
                                }
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Filled.People,
                                    null,
                                    tint = if (seleccionado) Azul else GrisTexto,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    etiqueta,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (seleccionado) Azul else GrisOscuro,
                                    fontWeight = if (seleccionado) FontWeight.SemiBold
                                    else FontWeight.Normal
                                )
                            }
                            if (seleccionado) {
                                Icon(
                                    Icons.Filled.Check,
                                    null,
                                    tint = Azul,
                                    modifier = Modifier.size(16.dp)
                                )
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { mostrarFiltroParticipantes = false }) {
                    Text("Cerrar", color = GrisTexto)
                }
            }
        )
    }

    // Diálogo filtro por fecha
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
                }) { Text("Aplicar", color = Azul) }
            },
            dismissButton = {
                TextButton(onClick = {
                    fechaSeleccionada = ""
                    mostrarDialogoFecha = false
                }) { Text("Cancelar", color = GrisTexto) }
            }
        )
    }
}

// Card del evento con colores por deporte
@Composable
private fun EventoActividadCard(
    evento: EventoActividad,
    yaUnido: Boolean,
    cargando: Boolean,
    onUnirse: () -> Unit,
    onSalir: () -> Unit,
    onVerDetalle: () -> Unit
) {
    val lleno = evento.participantes >= evento.maxParticipantes
    val ocupacion = if (evento.maxParticipantes > 0)
        evento.participantes.toFloat() / evento.maxParticipantes.toFloat()
    else 0f
    val colorDeporte = colorParaDeporte(evento.deporte)
    val emoji = evento.emoji.ifEmpty { emojiParaDeporte(evento.deporte) }

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onVerDetalle() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (lleno) RojoClaro else Blanco
        ),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    // Icono con color del deporte
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(colorDeporte.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(emoji, fontSize = 22.sp)
                    }
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text(
                            evento.titulo,
                            style = MaterialTheme.typography.titleSmall,
                            color = if (lleno) Rojo else GrisOscuro,
                            fontWeight = FontWeight.Bold
                        )
                        // Badge deporte con su color
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = colorDeporte.copy(alpha = 0.12f)
                        ) {
                            Text(
                                evento.deporte,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = colorDeporte,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                // Participantes sin fondo
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Filled.People,
                        null,
                        modifier = Modifier.size(13.dp),
                        tint = if (lleno) Rojo else GrisTexto
                    )
                    Spacer(Modifier.width(3.dp))
                    Text(
                        "${evento.participantes}/${evento.maxParticipantes}",
                        style = MaterialTheme.typography.labelSmall,
                        color = if (lleno) Rojo else GrisTexto,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(Modifier.height(10.dp))

            // Fecha, hora y ubicación
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Filled.CalendarMonth,
                        null,
                        modifier = Modifier.size(13.dp),
                        tint = GrisTexto
                    )
                    Spacer(Modifier.width(3.dp))
                    Text(
                        evento.fecha.ifEmpty { "Sin fecha" },
                        style = MaterialTheme.typography.bodySmall,
                        color = GrisTexto
                    )
                    if (evento.hora.isNotEmpty()) {
                        Spacer(Modifier.width(6.dp))
                        Icon(
                            Icons.Filled.Schedule,
                            null,
                            modifier = Modifier.size(13.dp),
                            tint = GrisTexto
                        )
                        Spacer(Modifier.width(3.dp))
                        Text(
                            evento.hora,
                            style = MaterialTheme.typography.bodySmall,
                            color = GrisTexto
                        )
                    }
                }
                if (evento.ubicacion.isNotEmpty()) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Filled.LocationOn,
                            null,
                            modifier = Modifier.size(13.dp),
                            tint = GrisTexto
                        )
                        Text(
                            evento.ubicacion,
                            style = MaterialTheme.typography.bodySmall,
                            color = GrisTexto
                        )
                    }
                }
            }

            Spacer(Modifier.height(8.dp))

            // Barra de progreso con color del deporte o rojo si lleno
            LinearProgressIndicator(
                progress = { ocupacion.coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(RoundedCornerShape(50)),
                color = if (lleno) Rojo else colorDeporte,
                trackColor = GrisBorde
            )

            Spacer(Modifier.height(10.dp))

            // Botones
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Botón ver detalle
                OutlinedButton(
                    onClick = onVerDetalle,
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(8.dp),
                    contentPadding = PaddingValues(vertical = 8.dp)
                ) {
                    Icon(
                        Icons.Filled.Info,
                        null,
                        modifier = Modifier.size(14.dp),
                        tint = Azul
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        "Detalle",
                        style = MaterialTheme.typography.labelMedium,
                        color = Azul
                    )
                }

                // Botón unirse / desapuntarse con estado de carga
                if (yaUnido) {
                    OutlinedButton(
                        onClick = onSalir,
                        enabled = !cargando,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(vertical = 8.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Rojo)
                    ) {
                        if (cargando) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(14.dp),
                                color = Rojo,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(
                                Icons.Filled.ExitToApp,
                                null,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                "Salir",
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                } else {
                    Button(
                        onClick = onUnirse,
                        enabled = !lleno && !cargando,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(vertical = 8.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = colorDeporte,
                            disabledContainerColor = GrisBorde
                        )
                    ) {
                        if (cargando) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(14.dp),
                                color = Blanco,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text(
                                if (lleno) "Completo" else "Unirse",
                                style = MaterialTheme.typography.labelMedium,
                                color = if (lleno) GrisTexto else Blanco
                            )
                        }
                    }
                }
            }
        }
    }
}

// Card de detalle del evento con X para cerrar
@Composable
private fun DetalleEventoSheet(
    evento: EventoActividad,
    yaUnido: Boolean,
    cargando: Boolean,
    onUnirse: () -> Unit,
    onSalir: () -> Unit,
    onCerrar: () -> Unit
) {
    val lleno = evento.participantes >= evento.maxParticipantes
    val colorDeporte = colorParaDeporte(evento.deporte)
    val emoji = evento.emoji.ifEmpty { emojiParaDeporte(evento.deporte) }
    val ocupacion = if (evento.maxParticipantes > 0)
        evento.participantes.toFloat() / evento.maxParticipantes.toFloat()
    else 0f

    Dialog(onDismissRequest = onCerrar) {
        Card(
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = Blanco),
            elevation = CardDefaults.cardElevation(8.dp),
            modifier = Modifier
                .fillMaxWidth()
                .wrapContentHeight()
        ) {
            Column(modifier = Modifier.padding(20.dp)) {

                // Cabecera: emoji + título + X
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(colorDeporte.copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(emoji, fontSize = 24.sp)
                        }
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(
                                evento.titulo,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = GrisOscuro
                            )
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = colorDeporte.copy(alpha = 0.12f)
                            ) {
                                Text(
                                    evento.deporte,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colorDeporte,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }
                    // Botón X para cerrar
                    IconButton(
                        onClick = onCerrar,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            Icons.Filled.Close,
                            contentDescription = "Cerrar",
                            tint = GrisTexto,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                }

                Spacer(Modifier.height(16.dp))
                HorizontalDivider(color = GrisBorde)
                Spacer(Modifier.height(12.dp))

                // Creador
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(AzulContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            evento.nombreCreador.firstOrNull()?.uppercaseChar()?.toString() ?: "?",
                            fontWeight = FontWeight.Bold,
                            color = Azul,
                            fontSize = 14.sp
                        )
                    }
                    Spacer(Modifier.width(8.dp))
                    Column {
                        Text(
                            "Organizado por",
                            style = MaterialTheme.typography.labelSmall,
                            color = GrisTexto
                        )
                        Text(
                            evento.nombreCreador.ifEmpty { "Usuario" },
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = GrisOscuro
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))

                // Fecha y hora
                InfoFila(
                    icono = Icons.Filled.CalendarMonth,
                    etiqueta = "Fecha",
                    valor = "${evento.fecha.ifEmpty { "Sin fecha" }}  ${evento.hora}"
                )

                Spacer(Modifier.height(8.dp))

                // Ubicación
                InfoFila(
                    icono = Icons.Filled.LocationOn,
                    etiqueta = "Ubicación",
                    valor = evento.ubicacion.ifEmpty { "Sin ubicación" }
                )

                Spacer(Modifier.height(8.dp))

                // Participantes + barra
                InfoFila(
                    icono = Icons.Filled.People,
                    etiqueta = "Participantes",
                    valor = "${evento.participantes} de ${evento.maxParticipantes}"
                )
                Spacer(Modifier.height(6.dp))
                LinearProgressIndicator(
                    progress = { ocupacion.coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(6.dp)
                        .clip(RoundedCornerShape(50)),
                    color = if (lleno) Rojo else colorDeporte,
                    trackColor = GrisBorde
                )

                // Descripción
                if (evento.descripcion.isNotEmpty()) {
                    Spacer(Modifier.height(12.dp))
                    HorizontalDivider(color = GrisBorde)
                    Spacer(Modifier.height(8.dp))
                    Text(
                        "Descripción",
                        style = MaterialTheme.typography.labelSmall,
                        color = GrisTexto
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        evento.descripcion,
                        style = MaterialTheme.typography.bodyMedium,
                        color = GrisOscuro
                    )
                }

                // Banner estado (lleno / ya apuntado)
                if (lleno || yaUnido) {
                    Spacer(Modifier.height(12.dp))
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = if (lleno) RojoClaro else VerdeContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                if (lleno) Icons.Filled.Block else Icons.Filled.CheckCircle,
                                null,
                                tint = if (lleno) Rojo else Verde,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                if (lleno) "Este evento está completo"
                                else "Ya estás apuntado a este evento",
                                style = MaterialTheme.typography.bodySmall,
                                color = if (lleno) Rojo else VerdeOscuro,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                Spacer(Modifier.height(16.dp))

                // Botón de acción principal
                if (yaUnido) {
                    Button(
                        onClick = onSalir,
                        enabled = !cargando,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = Rojo),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        if (cargando) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                color = Blanco,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Icon(Icons.Filled.ExitToApp, null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Desapuntarme", color = Blanco)
                        }
                    }
                } else if (!lleno) {
                    Button(
                        onClick = onUnirse,
                        enabled = !cargando,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.buttonColors(containerColor = colorDeporte),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        if (cargando) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(16.dp),
                                color = Blanco,
                                strokeWidth = 2.dp
                            )
                        } else {
                            Text("Unirse al evento", color = Blanco)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InfoFila(
    icono: androidx.compose.ui.graphics.vector.ImageVector,
    etiqueta: String,
    valor: String
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(
            icono,
            null,
            tint = Azul,
            modifier = Modifier.size(16.dp)
        )
        Spacer(Modifier.width(8.dp))
        Column {
            Text(
                etiqueta,
                style = MaterialTheme.typography.labelSmall,
                color = GrisTexto
            )
            Text(
                valor,
                style = MaterialTheme.typography.bodyMedium,
                color = GrisOscuro
            )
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