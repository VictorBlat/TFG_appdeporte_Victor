package com.example.tfg_appdeporte_victor.viewmodel

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tfg_appdeporte_victor.repository.RachaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class RachaUiData(
    val rachaActual: Int = 0,
    val totalDias: Int = 0
)

@RequiresApi(Build.VERSION_CODES.O)
class RachaViewModel : ViewModel() {

    private val repository = RachaRepository()

    private val _uiState = MutableStateFlow(RachaUiData())
    val uiState: StateFlow<RachaUiData> = _uiState

    init {
        registrarYCargar()
    }

    @RequiresApi(Build.VERSION_CODES.O)
    private fun registrarYCargar() {
        viewModelScope.launch {
            try {
                // Registrar conexión de hoy automáticamente
                repository.registrarConexionHoy()
                val racha = repository.obtenerRachaActual()
                val total = repository.obtenerTotalDiasConectado()
                _uiState.value = RachaUiData(
                    rachaActual = racha,
                    totalDias = total
                )
            } catch (_: Exception) {}
        }
    }
}