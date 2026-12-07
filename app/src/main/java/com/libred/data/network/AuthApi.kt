package com.libred.data.network

import com.libred.data.model.auth.DiaryPageContext
import com.libred.data.model.auth.LoginResponse
import com.libred.data.model.school.SchoolSelection
import com.libred.data.network.ApiConfig.BASE_API_URL
import com.libred.data.network.ApiConfig.DIARY_PAGE_URL
import com.libred.data.network.ApiConfig.MAIN_PAGE_URL
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.forms.submitForm
import io.ktor.client.request.header
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpHeaders
import io.ktor.http.Parameters
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.jsonPrimitive

class AuthApi(
    private val client: HttpClient,
) {
    data class LoginData(
        val salt: String,
        val lt: String,
        val ver: String,
    )

    suspend fun getLoginData(): LoginData {
        val response: JsonObject =
            client
                .submitForm(
                    url = "$BASE_API_URL/auth/getdata",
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
        school: SchoolSelection,
    ): LoginResponse {
        val hashes =
            PasswordHasher.hash(
                password = password,
                salt = loginData.salt,
            )

        val formParameters =
            Parameters.build {
                append("LoginType", "1")
                append("cid", school.cid.toString())
                append("sid", school.sid.toString())
                append("pid", school.pid.toString())
                append("cn", school.cn.toString())
                append("sft", school.sft.toString())
                append("scid", school.scid.toString())
                append("UN", username)
                append("PW", hashes.pw)
                append("lt", loginData.lt)
                append("pw2", hashes.pw2)
                append("ver", loginData.ver)
            }

        return client
            .submitForm(
                url = "$BASE_API_URL/login",
                formParameters = formParameters,
            ).body()
    }

    suspend fun openMainPage(at: String) {
        client
            .submitForm(
                url = MAIN_PAGE_URL,
                formParameters = Parameters.build {
                    append("at", at)
                },
            ).bodyAsText()
    }

    suspend fun openDiaryPage(at: String): DiaryPageContext {
        val html =
            client
                .submitForm(
                    url = DIARY_PAGE_URL,
                    formParameters = Parameters.build {
                        append("at", at)
                        append("VER", System.currentTimeMillis().toString())
                    },
                ) {
                    header(HttpHeaders.Referrer, MAIN_PAGE_URL)
                }.bodyAsText()

        return DiaryPageParser.parse(html)
    }
}
