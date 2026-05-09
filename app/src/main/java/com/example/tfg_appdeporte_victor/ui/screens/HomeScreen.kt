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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.tfg_appdeporte_victor.model.EventoResumen
import com.example.tfg_appdeporte_victor.ui.theme.*
import com.example.tfg_appdeporte_victor.viewmodel.HomeUiState
import com.example.tfg_appdeporte_victor.viewmodel.HomeViewModel

@Composable
fun HomeScreen(
    viewModel: HomeViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    when (uiState) {
        is HomeUiState.Loading -> {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator(color = Azul)
            }
        }
        is HomeUiState.Error -> {
            val error = uiState as HomeUiState.Error
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(error.mensaje, color = MaterialTheme.colorScheme.error)
                    Spacer(Modifier.height(8.dp))
                    Button(onClick = { viewModel.cargarDatos() }) {
                        Text("Reintentar")
                    }
                }
            }
        }
        is HomeUiState.Success -> {
            val datos = uiState as HomeUiState.Success
            HomeContenido(eventos = datos.eventos)
        }
    }
}

@Composable
private fun HomeContenido(eventos: List<EventoResumen>) {
    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(GrisClaro),
        contentPadding = PaddingValues(bottom = 16.dp)
    ) {
        // Estadísticas
        item { SeccionEstadisticas() }

        // Banner hero
        item { BannerHero() }

        // Próximos eventos
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Próximos Eventos",
                    style = MaterialTheme.typography.titleMedium,
                    color = GrisOscuro
                )
                TextButton(onClick = { }) {
                    Text(
                        text = "Ver todos",
                        color = Azul,
                        style = MaterialTheme.typography.bodyMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // Lista de eventos
        items(eventos) { evento ->
            EventoCardNuevo(evento = evento)
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun SeccionEstadisticas() {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        EstadisticaCard(
            icono = Icons.Filled.CalendarMonth,
            valor = "24",
            etiqueta = "Eventos",
            colorIcono = IconoAzul,
            modifier = Modifier.weight(1f)
        )
        EstadisticaCard(
            icono = Icons.Filled.People,
            valor = "156",
            etiqueta = "Amigos",
            colorIcono = IconoVerde,
            modifier = Modifier.weight(1f)
        )
        EstadisticaCard(
            icono = Icons.Filled.TrendingUp,
            valor = "7d",
            etiqueta = "Racha",
            colorIcono = IconoNaranja,
            modifier = Modifier.weight(1f)
        )
        EstadisticaCard(
            icono = Icons.Filled.EmojiEvents,
            valor = "12",
            etiqueta = "Trofeos",
            colorIcono = IconoMorado,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun EstadisticaCard(
    icono: ImageVector,
    valor: String,
    etiqueta: String,
    colorIcono: Color,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Blanco),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(
            modifier = Modifier
                .padding(10.dp)
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(colorIcono.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icono,
                    contentDescription = null,
                    tint = colorIcono,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(Modifier.height(6.dp))
            Text(
                text = valor,
                style = MaterialTheme.typography.titleMedium,
                color = GrisOscuro
            )
            Text(
                text = etiqueta,
                style = MaterialTheme.typography.bodySmall,
                color = GrisTexto
            )
        }
    }
}

@Composable
private fun BannerHero() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.horizontalGradient(
                    colors = listOf(Azul, AzulClaro)
                )
            )
            .padding(24.dp)
    ) {
        Column {
            Text(
                text = "¡Encuentra tu próximo partido!",
                style = MaterialTheme.typography.titleLarge,
                color = Blanco
            )
            Spacer(Modifier.height(6.dp))
            Text(
                text = "Únete a eventos deportivos cerca de ti",
                style = MaterialTheme.typography.bodyMedium,
                color = Blanco.copy(alpha = 0.85f)
            )
            Spacer(Modifier.height(16.dp))
            Button(
                onClick = { },
                colors = ButtonDefaults.buttonColors(
                    containerColor = Blanco,
                    contentColor = Azul
                ),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text(
                    text = "Explorar ahora",
                    fontWeight = FontWeight.SemiBold
                )
            }
        }
    }
    Spacer(Modifier.height(16.dp))
}

@Composable
fun EventoCardNuevo(evento: EventoResumen) {
    val ocupacion = if (evento.participantes > 0) {
        // Simulamos un máximo, cuando conectemos Supabase tendremos el dato real
        (evento.participantes.toFloat() / (evento.participantes + 2).toFloat())
            .coerceIn(0f, 1f)
    } else 0f

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Blanco),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(
                text = evento.titulo,
                style = MaterialTheme.typography.titleSmall,
                color = GrisOscuro
            )
            Spacer(Modifier.height(8.dp))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
                modifier = Modifier.fillMaxWidth()
            ) {
                // Fecha y hora
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Filled.CalendarMonth,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                        tint = GrisTexto
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "10 Mayo   18:00",
                        style = MaterialTheme.typography.bodySmall,
                        color = GrisTexto
                    )
                }
                // Participantes
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Filled.People,
                        contentDescription = null,
                        modifier = Modifier.size(14.dp),
                        tint = GrisTexto
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = "${evento.participantes}/14",
                        style = MaterialTheme.typography.bodySmall,
                        color = GrisTexto
                    )
                }
            }
            Spacer(Modifier.height(10.dp))
            // Barra de progreso de ocupación
            LinearProgressIndicator(
                progress = { ocupacion },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(5.dp)
                    .clip(RoundedCornerShape(50)),
                color = Azul,
                trackColor = GrisBorde
            )
        }
    }
}