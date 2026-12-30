package com.libred.data.network

import com.libred.data.model.auth.DiaryPageContext
import com.libred.data.model.auth.LoginResponse
import com.libred.data.model.school.SchoolForm
import com.libred.data.model.school.SchoolLevel
import com.libred.data.model.school.SchoolOption
import com.libred.data.model.school.SchoolSelection
import com.libred.data.network.ApiConfig.DIARY_PAGE_URL
import com.libred.data.network.ApiConfig.GET_AUTH_DATA_URL
import com.libred.data.network.ApiConfig.LOGIN_DATA_URL
import com.libred.data.network.ApiConfig.LOGIN_FORM_URL
import com.libred.data.network.ApiConfig.LOGIN_URL
import com.libred.data.network.ApiConfig.MAIN_PAGE_URL
import com.libred.data.network.ApiConfig.PREPARE_LOGIN_FORM_URL
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.forms.submitForm
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.statement.bodyAsText
import io.ktor.http.HttpHeaders
import io.ktor.http.Parameters
import kotlinx.serialization.json.JsonArray
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonPrimitive

class AuthApi(
    private val client: HttpClient,
) {
    data class LoginData(
        val salt: String,
        val lt: String,
        val ver: String,
    )

    suspend fun getSchoolForm(): SchoolForm {
        val loginData: JsonObject =
            client
                .get(LOGIN_DATA_URL) {
                    jsonHeaders()
                }.body()

        val cacheVer =
            loginData["cacheVer"]
                ?.jsonPrimitive
                ?.contentOrNull
                ?.takeIf { it.isNotBlank() }
                ?: error("Missing cacheVer")

        val form: JsonObject =
            client
                .get(PREPARE_LOGIN_FORM_URL) {
                    jsonHeaders()
                    parameter("cacheVer", cacheVer)
                }.body()

        val options =
            SchoolLevel.entries.associateWith { level ->
                parseOptions(form[level.optionsKey] as? JsonArray)
            }

        val selected =
            SchoolLevel.entries.associateWith { level ->
                form[level.apiName]
                    ?.let { runCatching { it.jsonPrimitive.contentOrNull }.getOrNull() }
                    ?.toIntOrNull()
                    ?.takeUnless { it == EMPTY_SELECTION }
            }

        return SchoolForm(
            cacheVer = cacheVer,
            options = options,
            selected = selected,
        )
    }

    suspend fun getSchoolOptions(
        cacheVer: String,
        level: SchoolLevel,
        selected: Map<SchoolLevel, Int?>,
    ): List<SchoolOption> {
        val response: JsonObject =
            client
                .get(LOGIN_FORM_URL) {
                    jsonHeaders()

                    SchoolLevel.entries.take(level.ordinal + 1).forEach { item ->
                        selected[item]?.let { value ->
                            parameter(item.apiName, value)
                        }
                    }

                    parameter("LASTNAME", level.apiName)
                    parameter("cacheVer", cacheVer)
                }.body()

        return parseOptions(response["items"] as? JsonArray)
    }

    suspend fun getLoginData(): LoginData {
        val response: JsonObject =
            client
                .submitForm(
                    url = GET_AUTH_DATA_URL,
                ).body()

        return LoginData(
            salt = response.getValue("salt").jsonPrimitive.content,
            lt = response.getValue("lt").jsonPrimitive.content,
            ver = response.getValue("ver").jsonPrimitive.content,
        )
    }

    suspend fun login(
        username: String,
        hashes: PasswordHashes,
        loginData: LoginData,
        school: SchoolSelection,
    ): LoginResponse {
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
                url = LOGIN_URL,
                formParameters = formParameters,
            ).body()
    }

    suspend fun openMainPage(at: String) {
        client
            .submitForm(
                url = MAIN_PAGE_URL,
                formParameters =
                    Parameters.build {
                        append("at", at)
                    },
            ).bodyAsText()
    }

    suspend fun openDiaryPage(at: String): DiaryPageContext {
        val html =
            client
                .submitForm(
                    url = DIARY_PAGE_URL,
                    formParameters =
                        Parameters.build {
                            append("at", at)
                            append("VER", System.currentTimeMillis().toString())
                        },
                ) {
                    header(HttpHeaders.Referrer, MAIN_PAGE_URL)
                }.bodyAsText()

        return DiaryPageParser.parse(html)
    }

    private fun parseOptions(value: JsonArray?): List<SchoolOption> =
        value.orEmpty().mapNotNull { item ->
            val option = item as? JsonObject ?: return@mapNotNull null
            val id =
                option["id"]
                    ?.let { runCatching { it.jsonPrimitive.contentOrNull }.getOrNull() }
                    ?.toIntOrNull()
                    ?: return@mapNotNull null
            val name =
                option["name"]
                    ?.let { runCatching { it.jsonPrimitive.contentOrNull }.getOrNull() }
                    .orEmpty()

            SchoolOption(id = id, name = name)
        }

    private fun io.ktor.client.request.HttpRequestBuilder.jsonHeaders() {
        header(HttpHeaders.Accept, "application/json, text/plain, */*")
    }

    private companion object {
        const val EMPTY_SELECTION = -999999
    }
}
