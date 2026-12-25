package com.libred.data.network

import com.libred.data.network.ApiConfig.BASE_URL
import com.libred.data.storage.PersistentCookiesStorage
import io.ktor.client.HttpClient
import io.ktor.client.engine.android.Android
import io.ktor.client.plugins.DefaultRequest
import io.ktor.client.plugins.HttpTimeout
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.cookies.HttpCookies
import io.ktor.client.request.header
import io.ktor.http.HttpHeaders
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

fun createApiHttpClient(cookiesStorage: PersistentCookiesStorage): HttpClient =
    HttpClient(Android) {
        expectSuccess = true

        install(DefaultRequest) {
            header("X-Requested-With", "XMLHttpRequest")
            header(HttpHeaders.Origin, BASE_URL)
            header(HttpHeaders.Referrer, "$BASE_URL/")
        }

        install(ContentNegotiation) {
            json(
                Json {
                    ignoreUnknownKeys = true
                    coerceInputValues = true
                },
            )
        }

        install(HttpCookies) {
            storage = cookiesStorage
        }

        install(HttpTimeout) {
            requestTimeoutMillis = 30_000
            connectTimeoutMillis = 15_000
            socketTimeoutMillis = 30_000
        }
    }
