package com.example.tfg_appdeporte_victor.data

import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.realtime.Realtime

object SupabaseClient {

   private const val SUPABASE_URL = "https://mxxvdcmvpincdgupqrdw.supabase.co"
    private const val SUPABASE_KEY = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6Im14eHZkY212cGluY2RndXBxcmR3Iiwicm9sZSI6ImFub24iLCJpYXQiOjE3NzgyMDE5NTEsImV4cCI6MjA5Mzc3Nzk1MX0.xjZj93m8_obStOwP_MwG49xkuFlX-vsdl-k0eqytXFc"

    val client = createSupabaseClient(
        supabaseUrl = SUPABASE_URL,
        supabaseKey = SUPABASE_KEY
    ) {
        install(Auth)
        install(Postgrest)
        //install(Realtime)
    }
}