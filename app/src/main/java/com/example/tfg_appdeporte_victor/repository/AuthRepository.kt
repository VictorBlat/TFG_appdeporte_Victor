package com.example.tfg_appdeporte_victor.repository

import com.example.tfg_appdeporte_victor.data.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.postgrest.from

class AuthRepository {

    private val client = SupabaseClient.client
    private val auth = client.auth

    suspend fun registrar(email: String, password: String) {
        auth.signUpWith(Email) {
            this.email = email
            this.password = password
        }
    }

    suspend fun iniciarSesion(email: String, password: String) {
        // 1. Intentar login — traducir errores de Supabase a mensajes amigables
        try {
            auth.signInWith(Email) {
                this.email = email
                this.password = password
            }
        } catch (e: Exception) {
            throw Exception(traducirErrorLogin(e.message ?: ""))
        }

        // 2. Login correcto — comprobar si el usuario está baneado
        val usuarioId = auth.currentUserOrNull()?.id ?: return
        val baneado = try {
            client.from("usuario_baneado")
                .select { filter {
                    eq("usuario_id", usuarioId)
                    eq("activo", true)
                }}
                .decodeList<Map<String, String>>()
                .isNotEmpty()
        } catch (_: Exception) { false }

        if (baneado) {
            // Cerrar sesión inmediatamente para que no pueda entrar
            auth.signOut()
            throw Exception("Tu cuenta ha sido suspendida. Contacta con soporte si crees que es un error.")
        }
    }

    suspend fun cerrarSesion() {
        auth.signOut()
    }

    fun usuarioActual() = auth.currentUserOrNull()

    // Traduce los mensajes de error de Supabase a texto legible en español
    private fun traducirErrorLogin(mensajeOriginal: String): String {
        val msg = mensajeOriginal.lowercase()
        return when {
            msg.contains("invalid login credentials") ||
                    msg.contains("invalid_credentials") ||
                    msg.contains("wrong password") ||
                    msg.contains("user not found") ->
                "Email o contraseña incorrectos. Comprueba tus datos e inténtalo de nuevo."

            msg.contains("email not confirmed") ||
                    msg.contains("email_not_confirmed") ->
                "Debes confirmar tu email antes de iniciar sesión. Revisa tu bandeja de entrada."

            msg.contains("too many requests") ||
                    msg.contains("rate limit") ->
                "Demasiados intentos fallidos. Espera unos minutos e inténtalo de nuevo."

            msg.contains("network") ||
                    msg.contains("connection") ||
                    msg.contains("unable to resolve") ->
                "Sin conexión a internet. Comprueba tu red e inténtalo de nuevo."

            else ->
                "No se pudo iniciar sesión. Inténtalo de nuevo."
        }
    }
}