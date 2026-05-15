package com.example.tfg_appdeporte_victor.ui.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.tfg_appdeporte_victor.ui.screens.*

object Routes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val HOME = "home"
    const val ACTIVIDADES = "actividades"
    const val CREAR_EVENTO = "crear_evento"
    const val CHAT = "chat"
    const val CHAT_CONVERSACION = "chat_conversacion/{chatId}/{chatNombre}"
    const val PERFIL = "perfil"

    fun chatConversacion(chatId: String, chatNombre: String) =
        "chat_conversacion/$chatId/$chatNombre"
}

val itemsBottomNav = listOf(
    BottomNavItem.Inicio,
    BottomNavItem.Actividades,
    BottomNavItem.CrearEvento,
    BottomNavItem.Chat,
    BottomNavItem.Perfil
)

val rutasConMenu = listOf(
    Routes.HOME,
    Routes.ACTIVIDADES,
    Routes.CREAR_EVENTO,
    Routes.CHAT,
    Routes.PERFIL
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val rutaActual = navBackStackEntry?.destination?.route

    val mostrarMenu = rutaActual in rutasConMenu

    Scaffold(
        topBar = {
            if (mostrarMenu) {
                TopAppBar(
                    title = {
                        Text(
                            text = when (rutaActual) {
                                Routes.HOME -> "App Deporte"
                                Routes.ACTIVIDADES -> "Actividades"
                                Routes.CREAR_EVENTO -> "Nuevo Evento"
                                Routes.CHAT -> "Mensajes"
                                Routes.PERFIL -> "Mi Perfil"
                                else -> ""
                            },
                            fontWeight = FontWeight.Bold
                        )
                    },
                    actions = {
                        when (rutaActual) {
                            Routes.HOME -> {
                                IconButton(onClick = { /* notificaciones */ }) {
                                    Icon(
                                        imageVector = Icons.Filled.Notifications,
                                        contentDescription = "Notificaciones"
                                    )
                                }
                            }
                            Routes.ACTIVIDADES -> {
                                IconButton(onClick = { /* búsqueda */ }) {
                                    Icon(
                                        imageVector = Icons.Filled.Search,
                                        contentDescription = "Buscar"
                                    )
                                }
                            }
                            Routes.PERFIL -> {
                                IconButton(onClick = { /* ajustes */ }) {
                                    Icon(
                                        imageVector = Icons.Filled.Settings,
                                        contentDescription = "Ajustes"
                                    )
                                }
                            }
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.surface,
                        titleContentColor = MaterialTheme.colorScheme.onSurface
                    )
                )
            }
        },
        bottomBar = {
            if (mostrarMenu) {
                NavigationBar {
                    itemsBottomNav.forEach { item ->
                        val seleccionado = rutaActual == item.route
                        NavigationBarItem(
                            selected = seleccionado,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = {
                                Icon(
                                    imageVector = if (seleccionado)
                                        item.iconoSeleccionado
                                    else
                                        item.iconoNoSeleccionado,
                                    contentDescription = item.titulo
                                )
                            },
                            label = { Text(item.titulo) }
                        )
                    }
                }
            }
        }
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = Routes.LOGIN,
            modifier = Modifier.padding(paddingValues)
        ) {
            composable(Routes.LOGIN) {
                LoginScreen(
                    onLoginExitoso = {
                        navController.navigate(Routes.HOME) {
                            popUpTo(Routes.LOGIN) { inclusive = true }
                        }
                    },
                    onIrARegistro = {
                        navController.navigate(Routes.REGISTER)
                    }
                )
            }
            composable(Routes.REGISTER) {
                RegisterScreen(
                    onRegistroExitoso = {
                        navController.navigate(Routes.HOME) {
                            popUpTo(Routes.LOGIN) { inclusive = true }
                        }
                    },
                    onIrALogin = {
                        navController.popBackStack()
                    }
                )
            }
            composable(Routes.HOME) {
                HomeScreen()
            }
            composable(Routes.ACTIVIDADES) {
                ActividadesScreen()
            }
            composable(Routes.CREAR_EVENTO) {
                CrearEventoScreen()
            }
            composable(Routes.CHAT) {
                ChatScreen(
                    onEntrarChat = { chatId, chatNombre ->
                        navController.navigate(Routes.chatConversacion(chatId, chatNombre))
                    }
                )
            }
            composable(Routes.CHAT_CONVERSACION) { backStackEntry ->
                val chatId = backStackEntry.arguments?.getString("chatId") ?: ""
                val chatNombre = backStackEntry.arguments?.getString("chatNombre") ?: ""
                ChatConversacionScreen(
                    chatId = chatId,
                    chatNombre = chatNombre,
                    onVolver = { navController.popBackStack() }
                )
            }
            composable(Routes.PERFIL) {
                PerfilScreen(
                    onCerrarSesion = {
                        navController.navigate(Routes.LOGIN) {
                            popUpTo(0) { inclusive = true }
                        }
                    }
                )
            }
        }
    }
}