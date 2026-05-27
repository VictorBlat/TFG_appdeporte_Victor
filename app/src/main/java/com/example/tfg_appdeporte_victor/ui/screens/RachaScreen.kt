package com.example.tfg_appdeporte_victor.ui.screens

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.tfg_appdeporte_victor.ui.theme.*
import com.example.tfg_appdeporte_victor.viewmodel.RachaViewModel

@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun RachaScreen(
    viewModel: RachaViewModel = viewModel()
) {
    val datos by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(GrisClaro)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(24.dp))

        // Card principal de racha
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(listOf(AzulOscuro, Azul)),
                    RoundedCornerShape(20.dp)
                )
                .padding(32.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text("🔥", fontSize = 64.sp)
                Spacer(Modifier.height(12.dp))
                Text(
                    text = "${datos.rachaActual}",
                    fontSize = 72.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Blanco
                )
                Text(
                    text = if (datos.rachaActual == 1) "día de racha" else "días de racha",
                    style = MaterialTheme.typography.titleMedium,
                    color = Blanco.copy(alpha = 0.85f)
                )
            }
        }

        Spacer(Modifier.height(24.dp))

        // Stats adicionales
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Card(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Blanco),
                elevation = CardDefaults.cardElevation(1.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("📅", fontSize = 28.sp)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "${datos.totalDias}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = GrisOscuro
                    )
                    Text(
                        "Total días",
                        style = MaterialTheme.typography.bodySmall,
                        color = GrisTexto
                    )
                }
            }

            Card(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = Blanco),
                elevation = CardDefaults.cardElevation(1.dp)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text("🏆", fontSize = 28.sp)
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "${datos.rachaActual}",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = GrisOscuro
                    )
                    Text(
                        "Racha actual",
                        style = MaterialTheme.typography.bodySmall,
                        color = GrisTexto
                    )
                }
            }
        }

        Spacer(Modifier.height(24.dp))

        // Mensaje motivacional
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp),
            colors = CardDefaults.cardColors(containerColor = AzulContainer),
            elevation = CardDefaults.cardElevation(0.dp)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text = when {
                        datos.rachaActual == 0 -> "¡Empieza hoy tu racha! 💪"
                        datos.rachaActual < 3 -> "¡Buen comienzo! Sigue conectándote cada día"
                        datos.rachaActual < 7 -> "¡Vas genial! No rompas la racha"
                        datos.rachaActual < 30 -> "¡Increíble! Llevas más de una semana seguida"
                        else -> "¡Eres una máquina! Racha legendaria 🔥"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = AzulOscuro,
                    fontWeight = FontWeight.Medium
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    "La racha se registra automáticamente cada vez que abres la app.",
                    style = MaterialTheme.typography.bodySmall,
                    color = GrisTexto
                )
            }
        }
    }
}