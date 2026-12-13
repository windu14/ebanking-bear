// File: app/src/main/java/com/ebanking/bear/data/remote/SupabaseConfig.kt
package com.ebanking.bear.data.remote

object SupabaseConfig {
    const val BASE_URL: String = "https://erzlbtwvyffbqdwfaemw.supabase.co/rest/v1/"
    const val API_KEY: String = "sb_publishable_MIxg5JgxOeBnyj3t0PTOrg_5vHENFz7"

    const val HEADER_API_KEY: String = "apikey"
    const val HEADER_AUTHORIZATION: String = "Authorization"
    const val HEADER_CONTENT_TYPE: String = "Content-Type"
    const val CONTENT_TYPE_JSON: String = "application/json"

    const val MAX_SUPPLY_BEAR: Double = 4000.0
    const val BASE_CAPITAL_IDR: Double = 2_000_000.0
    const val BASE_RATE_IDR: Double = 500.0
    const val MAX_RATE_IDR: Double = 1000.0
    const val DEFAULT_WELCOME_GRANT: Double = 100.0
}
