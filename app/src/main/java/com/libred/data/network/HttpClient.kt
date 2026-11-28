
package com.libred.data.network

import io.ktor.client.HttpClient
import io.ktor.client.engine.android.Android
import io.ktor.client.plugins.DefaultRequest
import io.ktor.client.plugins.contentnegotiation.ContentNegotiation
import io.ktor.client.plugins.cookies.AcceptAllCookiesStorage
import io.ktor.client.plugins.cookies.HttpCookies
import io.ktor.client.request.header
import io.ktor.http.HttpHeaders
import io.ktor.serialization.kotlinx.json.json
import kotlinx.serialization.json.Json

fun createSchoolHttpClient(): HttpClient =
    HttpClient(Android) {
        install(DefaultRequest) {
            header("X-Requested-With", "XMLHttpRequest")
            header(HttpHeaders.Origin, "http://drzd.ru")
            header(HttpHeaders.Referrer, "http://drzd.ru/")
        }

        install(ContentNegotiation) {
            json(
                Json {
                    ignoreUnknownKeys = true
                },
            )
        }

        install(HttpCookies) {
            storage = AcceptAllCookiesStorage()
        }
    }
