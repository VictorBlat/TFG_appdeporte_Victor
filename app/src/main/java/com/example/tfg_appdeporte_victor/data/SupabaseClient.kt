package com.example.tfg_appdeporte_victor.data

import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.realtime.Realtime

object SupabaseClient {

    // ⚠️ Sustituye estos valores por los tuyos de Supabase → Settings → API
    private const val SUPABASE_URL = "https://mxxvdcmvpincdgupqrdw.supabase.co"
    private const val SUPABASE_KEY = "sb_publishable__UF07QaWj3k8GfhkZZSmfQ_ctUqZv5E"

    val client = createSupabaseClient(
        supabaseUrl = SUPABASE_URL,
        supabaseKey = SUPABASE_KEY
    ) {
        install(Auth)
        install(Postgrest)
        install(Realtime)
    }
}