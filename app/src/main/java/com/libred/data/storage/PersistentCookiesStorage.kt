package com.libred.data.storage

import io.ktor.client.plugins.cookies.CookiesStorage
import io.ktor.client.plugins.cookies.fillDefaults
import io.ktor.client.plugins.cookies.matches
import io.ktor.http.Cookie
import io.ktor.http.Url
import io.ktor.http.parseServerSetCookieHeader
import io.ktor.http.renderSetCookieHeader

class PersistentCookiesStorage : CookiesStorage {
    private val cookies = mutableListOf<Cookie>()

    @Synchronized
    fun restore(rawCookies: List<String>) {
        cookies.clear()

        rawCookies.forEach { raw ->
            runCatching { parseServerSetCookieHeader(raw) }
                .getOrNull()
                ?.let { cookies.add(it) }
        }
    }

    @Synchronized
    fun snapshot(): List<String> = cookies.map { renderSetCookieHeader(it) }

    override suspend fun get(requestUrl: Url): List<Cookie> =
        synchronized(this) {
            val now = System.currentTimeMillis()

            cookies.removeAll { cookie ->
                val expired = cookie.expires?.timestamp?.let { it < now } ?: false
                val removed = cookie.maxAge?.let { it <= 0 } ?: false
                expired || removed
            }

            cookies.filter { it.matches(requestUrl) }
        }

    override suspend fun addCookie(
        requestUrl: Url,
        cookie: Cookie,
    ) {
        if (cookie.name.isBlank()) {
            return
        }

        val domain = cookie.domain
        if (!domain.isNullOrBlank() && !domainMatches(requestUrl, domain)) {
            return
        }

        synchronized(this) {
            cookies.removeAll { existing ->
                existing.name == cookie.name && existing.matches(requestUrl)
            }

            if ((cookie.maxAge ?: 1) > 0) {
                cookies.add(cookie.fillDefaults(requestUrl))
            }
        }
    }

    override fun close() {}

    private fun domainMatches(
        requestUrl: Url,
        domain: String,
    ): Boolean {
        val host = requestUrl.host.lowercase()
        val normalized = domain.lowercase().trimStart('.')

        return normalized.isNotEmpty() &&
            (host == normalized || host.endsWith(".$normalized"))
    }
}
