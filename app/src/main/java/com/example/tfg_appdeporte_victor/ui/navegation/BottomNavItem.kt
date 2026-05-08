package com.example.tfg_appdeporte_victor.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SportsSoccer
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.SportsSoccer
import androidx.compose.ui.graphics.vector.ImageVector

sealed class BottomNavItem(
    val route: String,
    val titulo: String,
    val iconoSeleccionado: ImageVector,
    val iconoNoSeleccionado: ImageVector
) {
    object Inicio : BottomNavItem(
        route = Routes.HOME,
        titulo = "Inicio",
        iconoSeleccionado = Icons.Filled.Home,
        iconoNoSeleccionado = Icons.Outlined.Home
    )
    object Actividades : BottomNavItem(
        route = Routes.ACTIVIDADES,
        titulo = "Actividades",
        iconoSeleccionado = Icons.Filled.SportsSoccer,
        iconoNoSeleccionado = Icons.Outlined.SportsSoccer
    )
    object CrearEvento : BottomNavItem(
        route = Routes.CREAR_EVENTO,
        titulo = "Crear",
        iconoSeleccionado = Icons.Filled.Add,
        iconoNoSeleccionado = Icons.Outlined.Add
    )
    object Chat : BottomNavItem(
        route = Routes.CHAT,
        titulo = "Chat",
        iconoSeleccionado = Icons.Filled.ChatBubble,
        iconoNoSeleccionado = Icons.Outlined.ChatBubbleOutline
    )
    object Perfil : BottomNavItem(
        route = Routes.PERFIL,
        titulo = "Perfil",
        iconoSeleccionado = Icons.Filled.Person,
        iconoNoSeleccionado = Icons.Outlined.Person
    )
}