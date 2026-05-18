package com.example.tfg_appdeporte_victor.ui.screens

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.tfg_appdeporte_victor.model.Mision
import com.example.tfg_appdeporte_victor.ui.theme.*
import com.example.tfg_appdeporte_victor.viewmodel.TrofeosUiState
import com.example.tfg_appdeporte_victor.viewmodel.TrofeosViewModel

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun TrofeosScreen(
    viewModel: TrofeosViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(GrisClaro)
    ) {
        when (uiState) {
            is TrofeosUiState.Loading -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = Azul)
                }
            }

            is TrofeosUiState.Error -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text((uiState as TrofeosUiState.Error).mensaje, color = Rojo)
                        Spacer(Modifier.height(8.dp))
                        Button(
                            onClick = { viewModel.cargarMisiones() },
                            colors = ButtonDefaults.buttonColors(containerColor = Azul)
                        ) { Text("Reintentar") }
                    }
                }
            }

            is TrofeosUiState.Success -> {
                val datos = uiState as TrofeosUiState.Success
                val completadas = datos.misiones.count { it.completada }
                val pendientes = datos.misiones.count { !it.completada }

                LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Header trofeos
                    item {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(16.dp))
                                .background(Azul)
                                .padding(20.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text("🏆", fontSize = 48.sp)
                                Spacer(Modifier.height(8.dp))
                                Text(
                                    "${datos.totalTrofeos}",
                                    fontSize = 48.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = Blanco
                                )
                                Text(
                                    "trofeos conseguidos",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = Blanco.copy(alpha = 0.85f)
                                )
                                Spacer(Modifier.height(8.dp))
                                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                    Text(
                                        "✅ $completadas completadas",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Blanco.copy(alpha = 0.8f)
                                    )
                                    Text(
                                        "⏳ $pendientes pendientes",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = Blanco.copy(alpha = 0.8f)
                                    )
                                }
                                Spacer(Modifier.height(12.dp))
                                // Botón recargar misiones
                                OutlinedButton(
                                    onClick = { viewModel.cargarMisiones() },
                                    colors = ButtonDefaults.outlinedButtonColors(
                                        contentColor = Blanco
                                    ),
                                    border = ButtonDefaults.outlinedButtonBorder.copy(
                                        brush = androidx.compose.ui.graphics.SolidColor(
                                            Blanco.copy(alpha = 0.6f)
                                        )
                                    )
                                ) {
                                    Text("Actualizar misiones")
                                }
                            }
                        }
                    }

                    val misionesPendientes = datos.misiones.filter { !it.completada }
                    val misionesCompletadas = datos.misiones.filter { it.completada }

                    if (misionesPendientes.isNotEmpty()) {
                        item {
                            Text(
                                "En progreso",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = GrisOscuro
                            )
                        }
                        items(misionesPendientes, key = { it.id }) { mision ->
                            MisionCard(mision = mision)
                        }
                    }

                    if (misionesCompletadas.isNotEmpty()) {
                        item {
                            Spacer(Modifier.height(4.dp))
                            Text(
                                "Completadas",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = GrisOscuro
                            )
                        }
                        items(misionesCompletadas, key = { it.id }) { mision ->
                            MisionCard(mision = mision)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MisionCard(mision: Mision) {
    val progresoPct = if (mision.meta > 0) {
        mision.progreso.toFloat() / mision.meta.toFloat()
    } else 1f

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (mision.completada) AzulContainer else Blanco
        ),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (mision.completada) Azul else GrisBorde),
                contentAlignment = Alignment.Center
            ) {
                Text(mision.emoji, fontSize = 24.sp)
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        mision.titulo,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = if (mision.completada) AzulOscuro else GrisOscuro
                    )
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("🏆", fontSize = 12.sp)
                        Text(
                            " +${mision.trofeos}",
                            style = MaterialTheme.typography.labelSmall,
                            color = if (mision.completada) AzulOscuro else GrisTexto,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Text(
                    mision.descripcion,
                    style = MaterialTheme.typography.bodySmall,
                    color = GrisTexto
                )

                Spacer(Modifier.height(6.dp))

                LinearProgressIndicator(
                    progress = { progresoPct.coerceIn(0f, 1f) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(5.dp)
                        .clip(RoundedCornerShape(50)),
                    color = if (mision.completada) IconoVerde else Azul,
                    trackColor = GrisBorde
                )

                Spacer(Modifier.height(4.dp))

                Text(
                    text = if (mision.completada) "✅ Completada"
                    else "${mision.progreso}/${mision.meta}",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (mision.completada) IconoVerde else GrisTexto
                )
            }
        }
    }
}