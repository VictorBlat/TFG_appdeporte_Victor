package com.example.tfg_appdeporte_victor.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val LightColorScheme = lightColorScheme(
    primary = Azul,
    onPrimary = Blanco,
    primaryContainer = AzulContainer,
    onPrimaryContainer = AzulOscuro,
    secondary = AzulClaro,
    onSecondary = Blanco,
    background = GrisClaro,
    onBackground = GrisOscuro,
    surface = Blanco,
    onSurface = GrisOscuro,
    onSurfaceVariant = GrisTexto,
    outline = GrisBorde,
    error = Rojo,
    errorContainer = RojoClaro
)

@Composable
fun TFG_appdeporte_VictorTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    // Forzamos light theme para mantener la estética del diseño
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = Typography,
        content = content
    )
}