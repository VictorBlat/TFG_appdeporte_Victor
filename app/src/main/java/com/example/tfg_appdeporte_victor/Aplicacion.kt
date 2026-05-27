package com.example.tfg_appdeporte_victor

import android.app.Application
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import com.example.tfg_appdeporte_victor.data.SupabaseClient

class MyApp : Application() {
    override fun onCreate() {
        super.onCreate()
        CoroutineScope(Dispatchers.IO).launch {
            SupabaseClient.client
        }
    }
}