package com.example.tfg_appdeporte_victor

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import com.example.tfg_appdeporte_victor.ui.navigation.AppNavigation
import com.example.tfg_appdeporte_victor.ui.theme.TFG_appdeporte_VictorTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            TFG_appdeporte_VictorTheme {
                AppNavigation()
            }
        }
    }
}