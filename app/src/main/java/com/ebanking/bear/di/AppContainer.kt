// File: app/src/main/java/com/ebanking/bear/di/AppContainer.kt
package com.ebanking.bear.di

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.ebanking.bear.data.local.SessionManager
import com.ebanking.bear.data.remote.BearSupabaseApi
import com.ebanking.bear.data.remote.SupabaseConfig
import com.ebanking.bear.data.repository.BearBankRepository
import com.ebanking.bear.ui.state.BearBankViewModel
import io.ktor.client.HttpClient
import io.ktor.client.engine.android.Android
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.defaultRequest
import io.ktor.client.request.header
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

class AppContainer(context: Context) {

    private val appContext: Context = context.applicationContext

    private val json: Json = Json {
        ignoreUnknownKeys = true
        isLenient = true
        encodeDefaults = true
        coerceInputValues = true
    }

    private val httpClient: HttpClient = HttpClient(Android) {
        engine {
            connectTimeout = 15_000
            socketTimeout = 20_000
        }
        install(ContentNegotiation) {
            json(json)
        }
        defaultRequest {
            url(SupabaseConfig.BASE_URL)
            header(SupabaseConfig.HEADER_API_KEY, SupabaseConfig.API_KEY)
            header(SupabaseConfig.HEADER_AUTHORIZATION, "Bearer ${SupabaseConfig.API_KEY}")
            header(SupabaseConfig.HEADER_CONTENT_TYPE, SupabaseConfig.CONTENT_TYPE_JSON)
        }
    }

    private val supabaseApi: BearSupabaseApi = BearSupabaseApi(
        httpClient = httpClient,
        json = json
    )

    private val sessionManager: SessionManager = SessionManager(appContext)

    val repository: BearBankRepository = BearBankRepository(
        api = supabaseApi,
        sessionManager = sessionManager
    )

    val viewModelFactory: ViewModelProvider.Factory = object : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(BearBankViewModel::class.java)) {
                return BearBankViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }

    fun close() {
        httpClient.close()
    }
}
