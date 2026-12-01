package com.deenislam.app.data

import com.deenislam.app.BuildConfig
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.gotrue.Auth
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.realtime.Realtime
import io.ktor.client.engine.okhttp.OkHttp
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

/**
 * Supabase singleton.
 * Project: eprpctflkquwapchlsnr (ap-southeast-1)
 * URL: https://eprpctflkquwapchlsnr.supabase.co
 *
 * Only the ANON (publishable) key is used here — safe for client apps.
 * NEVER embed the service_role / secret key in the app.
 */
object SupabaseClient {
    private var _client: SupabaseClient? = null

    val client: SupabaseClient
        get() = _client ?: init()

    fun init(): SupabaseClient {
        _client?.let { return it }
        return createSupabaseClient(
            supabaseUrl = BuildConfig.SUPABASE_URL,
            supabaseKey = BuildConfig.SUPABASE_ANON_KEY
        ) {
            defaultRequest {
                // Ktor defaults
            }
            install(Auth)
            install(Postgrest)
            install(Realtime)
            install(ContentNegotiation) {
                json(Json { ignoreUnknownKeys = true; isLenient = true })
            }
            httpEngine = OkHttp
        }.also { _client = it }
    }
}
