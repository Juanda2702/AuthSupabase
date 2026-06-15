package com.example.auth.network

import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.gotrue.Auth

object SupabaseClient {
    const val SUPABASE_URL = "https://hwhgmtmvcaqguwtrtriw.supabase.co"
    const val SUPABASE_KEY = "sb_publishable_AyGohiDD435VjWrFE2-ZLg_m--9G3j3"

    val client = createSupabaseClient(
        supabaseUrl = SUPABASE_URL,
        supabaseKey = SUPABASE_KEY
    ) {
        install(Auth)
    }
}