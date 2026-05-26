package com.example.tfg_appdeporte_victor.ui.navigation

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import com.example.tfg_appdeporte_victor.R
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.tfg_appdeporte_victor.model.Notificacion
import com.example.tfg_appdeporte_victor.model.TipoNotificacion
import com.example.tfg_appdeporte_victor.ui.screens.*
import com.example.tfg_appdeporte_victor.ui.theme.*
import com.example.tfg_appdeporte_victor.viewmodel.NotificacionesViewModel

object Routes {
    const val LOGIN = "login"
    const val REGISTER = "register"
    const val HOME = "home"
    const val ACTIVIDADES = "actividades"
    const val ACTIVIDADES_FILTRADO = "actividades/{deporte}"
    const val CREAR_EVENTO = "crear_evento"
    const val CHAT = "chat"
    const val CHAT_CONVERSACION = "chat_conversacion/{chatId}/{chatNombre}"
    const val PERFIL = "perfil"
    const val AMIGOS = "amigos"
    const val RACHA = "racha"
    const val TROFEOS = "trofeos"

    fun chatConversacion(chatId: String, chatNombre: String): String {
        val enc = java.net.URLEncoder.encode(chatNombre, "UTF-8")
        return "chat_conversacion/$chatId/$enc"
    }

    fun actividadesFiltradas(deporte: String) = "actividades/$deporte"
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
    Routes.PERFIL,
    Routes.AMIGOS,
    Routes.RACHA,
    Routes.TROFEOS
)

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val rutaActual = navBackStackEntry?.destination?.route
    val mostrarMenu = rutaActual in rutasConMenu

    // ViewModel de notificaciones compartido
    val notifViewModel: NotificacionesViewModel = viewModel()
    val notificaciones by notifViewModel.notificaciones.collectAsStateWithLifecycle()
    val mostrarPanel by notifViewModel.mostrarPanel.collectAsStateWithLifecycle()
    val hayNoLeidas = notificaciones.any { !it.leida }

    Scaffold(
        topBar = {
            if (mostrarMenu) {
                TopAppBar(
                    title = {
                        when (rutaActual) {
                            Routes.HOME -> {
                                Box(
                                    modifier = Modifier
                                        .size(140.dp)
                                        .clip(RoundedCornerShape(28.dp))
                                        .background(Blanco.copy(alpha = 0.2f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Image(
                                        painter = painterResource(id = R.mipmap.logo_normal_foreground),
                                        contentDescription = "SportApp Logo",
                                        contentScale = ContentScale.Fit,
                                        modifier = Modifier
                                            .size(280.dp)
                                    )
                                }
                            }
                            else -> Text(
                                text = when (rutaActual) {
                                    Routes.ACTIVIDADES -> "Actividades"
                                    Routes.CREAR_EVENTO -> "Nuevo Evento"
                                    Routes.CHAT -> "Mensajes"
                                    Routes.PERFIL -> "Mi Perfil"
                                    Routes.AMIGOS -> "Amigos"
                                    Routes.RACHA -> "Mi Racha"
                                    Routes.TROFEOS -> "Trofeos"
                                    else -> ""
                                },
                                fontWeight = FontWeight.Bold
                            )
                        }
                    },
                    navigationIcon = {
                        // Botón atrás para pantallas secundarias
                        if (rutaActual in listOf(
                                Routes.AMIGOS,
                                Routes.RACHA,
                                Routes.TROFEOS
                            )
                        ) {
                            IconButton(onClick = { navController.popBackStack() }) {
                                Icon(Icons.Filled.ArrowBack, contentDescription = "Volver")
                            }
                        }
                    },
                    actions = {
                        when (rutaActual) {
                            Routes.HOME -> {
                                // Campanita con badge de notificaciones
                                Box {
                                    IconButton(onClick = {
                                        notifViewModel.togglePanel()
                                        notifViewModel.marcarTodasLeidas()
                                    }) {
                                        Icon(
                                            Icons.Filled.Notifications,
                                            contentDescription = "Notificaciones"
                                        )
                                    }
                                    if (hayNoLeidas) {
                                        Box(
                                            modifier = Modifier
                                                .size(10.dp)
                                                .clip(CircleShape)
                                                .background(Rojo)
                                                .align(Alignment.TopEnd)
                                                .offset(x = (-4).dp, y = 4.dp)
                                        )
                                    }
                                }
                            }
                            Routes.ACTIVIDADES -> {
                                IconButton(onClick = { }) {
                                    Icon(Icons.Filled.Search, contentDescription = "Buscar")
                                }
                            }
                            Routes.PERFIL -> {
                                IconButton(onClick = { }) {
                                    Icon(Icons.Filled.Settings, contentDescription = "Ajustes")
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
            if (mostrarMenu && rutaActual in listOf(
                    Routes.HOME,
                    Routes.ACTIVIDADES,
                    Routes.CREAR_EVENTO,
                    Routes.CHAT,
                    Routes.PERFIL
                )
            ) {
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
        Box(modifier = Modifier.padding(paddingValues)) {
            NavHost(
                navController = navController,
                startDestination = Routes.LOGIN
            ) {
                composable(Routes.LOGIN) {
                    LoginScreen(
                        onLoginExitoso = {
                            navController.navigate(Routes.HOME) {
                                popUpTo(Routes.LOGIN) { inclusive = true }
                            }
                        },
                        onIrARegistro = { navController.navigate(Routes.REGISTER) }
                    )
                }
                composable(Routes.REGISTER) {
                    RegisterScreen(
                        onRegistroExitoso = {
                            navController.navigate(Routes.HOME) {
                                popUpTo(Routes.LOGIN) { inclusive = true }
                            }
                        },
                        onIrALogin = { navController.popBackStack() }
                    )
                }
                composable(Routes.HOME) {
                    HomeScreen(
                        onIrAActividades = { navController.navigate(Routes.ACTIVIDADES) },
                        onIrAActividadesFiltradas = { deporte ->
                            navController.navigate(Routes.actividadesFiltradas(deporte))
                        },
                        onIrAAmigos = { navController.navigate(Routes.AMIGOS) },
                        onIrARacha = { navController.navigate(Routes.RACHA) },
                        onIrATrofeos = { navController.navigate(Routes.TROFEOS) }
                    )
                }
                composable(Routes.ACTIVIDADES) {
                    ActividadesScreen()
                }
                composable(Routes.ACTIVIDADES_FILTRADO) { backStackEntry ->
                    val deporte = backStackEntry.arguments?.getString("deporte") ?: ""
                    ActividadesScreen(deporteInicial = deporte)
                }
                composable(Routes.CREAR_EVENTO) {
                    CrearEventoScreen(
                        onEventoCreado = {
                            navController.navigate(Routes.ACTIVIDADES) {
                                popUpTo(Routes.CREAR_EVENTO) { inclusive = true }
                            }
                        }
                    )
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
                    val chatNombreCod = backStackEntry.arguments?.getString("chatNombre") ?: ""
                    val chatNombre = try {
                        java.net.URLDecoder.decode(chatNombreCod, "UTF-8")
                    } catch (_: Exception) { chatNombreCod }
                    // Para chats dm| el nombre ya viene resuelto desde ChatScreen/AmigosScreen
                    val nombreVisible = chatNombre
                    ChatConversacionScreen(
                        chatId = chatId,
                        chatNombre = nombreVisible,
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
                composable(Routes.AMIGOS) {
                    AmigosScreen(
                        onIrAChat = { chatId, chatNombre ->
                            navController.navigate(Routes.chatConversacion(chatId, chatNombre))
                        }
                    )
                }
                composable(Routes.RACHA) {
                    RachaScreen()
                }
                composable(Routes.TROFEOS) {
                    TrofeosScreen()
                }
            }

            // Panel de notificaciones como Dialog
            if (mostrarPanel) {
                PanelNotificaciones(
                    notificaciones = notificaciones,
                    onCerrar = { notifViewModel.cerrarPanel() },
                    onEliminar = { id -> notifViewModel.eliminarNotificacion(id) },
                    onIrAAmigos = {
                        notifViewModel.cerrarPanel()
                        navController.navigate(Routes.AMIGOS)
                    },
                    onIrAActividades = {
                        notifViewModel.cerrarPanel()
                        navController.navigate(Routes.ACTIVIDADES)
                    }
                )
            }
        }
    }
}

@Composable
private fun PanelNotificaciones(
    notificaciones: List<Notificacion>,
    onCerrar: () -> Unit,
    onEliminar: (String) -> Unit,
    onIrAAmigos: () -> Unit,
    onIrAActividades: () -> Unit
) {
    Dialog(onDismissRequest = onCerrar) {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.75f),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = Blanco),
            elevation = CardDefaults.cardElevation(8.dp)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {

                // Header del panel
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Azul)
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            Icons.Filled.Notifications,
                            contentDescription = null,
                            tint = Blanco,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            "Notificaciones",
                            style = MaterialTheme.typography.titleMedium,
                            color = Blanco,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    IconButton(onClick = onCerrar) {
                        Icon(
                            Icons.Filled.Close,
                            contentDescription = "Cerrar",
                            tint = Blanco
                        )
                    }
                }

                // Lista de notificaciones
                if (notificaciones.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("🔔", fontSize = 48.sp)
                            Spacer(Modifier.height(12.dp))
                            Text(
                                "No tienes notificaciones",
                                style = MaterialTheme.typography.titleSmall,
                                color = GrisOscuro
                            )
                            Text(
                                "Te avisaremos de nuevos eventos\ny solicitudes de amistad",
                                style = MaterialTheme.typography.bodySmall,
                                color = GrisTexto
                            )
                        }
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(notificaciones, key = { it.id }) { notif ->
                            NotificacionCard(
                                notificacion = notif,
                                onEliminar = { onEliminar(notif.id) },
                                onAccion = {
                                    when (notif.tipo) {
                                        TipoNotificacion.SOLICITUD_AMISTAD -> onIrAAmigos()
                                        TipoNotificacion.NUEVO_EVENTO -> onIrAActividades()
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NotificacionCard(
    notificacion: Notificacion,
    onEliminar: () -> Unit,
    onAccion: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onAccion() },
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (!notificacion.leida) AzulContainer else GrisClaro
        ),
        elevation = CardDefaults.cardElevation(1.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Icono según tipo
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .clip(CircleShape)
                    .background(
                        when (notificacion.tipo) {
                            TipoNotificacion.SOLICITUD_AMISTAD -> IconoVerde.copy(alpha = 0.15f)
                            TipoNotificacion.NUEVO_EVENTO -> Azul.copy(alpha = 0.15f)
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = when (notificacion.tipo) {
                        TipoNotificacion.SOLICITUD_AMISTAD -> Icons.Filled.PersonAdd
                        TipoNotificacion.NUEVO_EVENTO -> Icons.Filled.SportsSoccer
                    },
                    contentDescription = null,
                    tint = when (notificacion.tipo) {
                        TipoNotificacion.SOLICITUD_AMISTAD -> IconoVerde
                        TipoNotificacion.NUEVO_EVENTO -> Azul
                    },
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    notificacion.titulo,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = GrisOscuro
                )
                Text(
                    notificacion.mensaje,
                    style = MaterialTheme.typography.bodySmall,
                    color = GrisTexto
                )
                Spacer(Modifier.height(4.dp))
                Text(
                    text = when (notificacion.tipo) {
                        TipoNotificacion.SOLICITUD_AMISTAD -> "Toca para ver"
                        TipoNotificacion.NUEVO_EVENTO -> "Toca para explorar"
                    },
                    style = MaterialTheme.typography.labelSmall,
                    color = Azul
                )
            }

            IconButton(
                onClick = onEliminar,
                modifier = Modifier.size(28.dp)
            ) {
                Icon(
                    Icons.Filled.Close,
                    contentDescription = "Eliminar",
                    tint = GrisTexto,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}