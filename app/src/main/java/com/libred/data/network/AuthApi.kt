
package com.libred.data.network

import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.forms.submitForm
import io.ktor.http.Parameters
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonPrimitive

private const val BASE_URL = "http://drzd.ru/webapi"

class AuthApi(
    private val client: HttpClient,
) {
    companion object {
        private const val CID = ""
        private const val SID = ""
        private const val PID = ""
        private const val CN = ""
        private const val SFT = ""
        private const val SCID = ""
    }

    data class LoginData(
        val salt: String,
        val lt: String,
        val ver: String,
    )

    suspend fun getLoginData(): LoginData {
        val response: JsonObject =
            client
                .submitForm(
                    url = "$BASE_URL/auth/getdata",
                ).body()

        return LoginData(
            salt = response.getValue("salt").jsonPrimitive.content,
            lt = response.getValue("lt").jsonPrimitive.content,
            ver = response.getValue("ver").jsonPrimitive.content,
        )
    }

    suspend fun login(
        username: String,
        password: String,
        loginData: LoginData,
    ): JsonObject {
        val hashes =
            PasswordHasher.hash(
                password = password,
                salt = loginData.salt,
            )

        val formParameters =
            Parameters.build {
                append("LoginType", "1")
                append("cid", CID)
                append("sid", SID)
                append("pid", PID)
                append("cn", CN)
                append("sft", SFT)
                append("scid", SCID)
                append("UN", username)
                append("PW", hashes.pw)
                append("lt", loginData.lt)
                append("pw2", hashes.pw2)
                append("ver", loginData.ver)
            }

        return client
            .submitForm(
                url = "$BASE_URL/login",
                formParameters = formParameters,
            ).body()
    }
}
