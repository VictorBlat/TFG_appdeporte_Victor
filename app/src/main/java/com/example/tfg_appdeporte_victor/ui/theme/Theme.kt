package com.example.tfg_appdeporte_victor.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable

private val LightColorScheme = lightColorScheme(
    primary = Azul,                    // naranja
    onPrimary = Blanco,
    primaryContainer = AzulContainer,  // verde claro
    onPrimaryContainer = AzulOscuro,
    secondary = Verde,
    onSecondary = Blanco,
    secondaryContainer = VerdeContainer,
    onSecondaryContainer = VerdeOscuro,
    tertiary = Acento,                 // azul como acento
    onTertiary = Blanco,
    tertiaryContainer = AcentoContainer,
    background = GrisClaro,
    onBackground = GrisOscuro,
    surface = Blanco,
    onSurface = GrisOscuro,
    onSurfaceVariant = GrisTexto,
    outline = GrisBorde,
    error = Rojo,
    onError = Blanco,
    errorContainer = RojoClaro,
    onErrorContainer = MagentaOscuro
)

@Composable
fun TFG_appdeporte_VictorTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = LightColorScheme,
        typography = Typography,
        content = content
    )
}