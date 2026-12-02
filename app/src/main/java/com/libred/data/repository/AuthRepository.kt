package com.libred.data.repository

import com.libred.data.network.AuthApi
import kotlinx.serialization.json.JsonObject

class AuthRepository(
    private val authApi: AuthApi,
) {
    suspend fun login(
        username: String,
        password: String,
    ): JsonObject {
        val loginData = authApi.getLoginData()

        return authApi.login(
            username = username,
            password = password,
            loginData = loginData,
        )
    }
}
