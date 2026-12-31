package com.libred.data.network

import com.libred.data.model.mail.MailFilter
import com.libred.data.model.mail.MailFilterContext
import com.libred.data.model.mail.MailRegistryOrder
import com.libred.data.model.mail.MailRegistryRequest
import com.libred.data.model.mail.MailRegistryResponse
import com.libred.data.network.ApiConfig.BASE_API_URL
import com.libred.data.network.ApiConfig.MAIN_PAGE_URL
import com.libred.data.network.ApiConfig.MAILBOX_PAGE_URL
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.client.statement.bodyAsText
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType

class MailApi(
    private val client: HttpClient,
) {
    suspend fun openMailbox(at: String) {
        client
            .get(MAILBOX_PAGE_URL) {
                parameter("at", at)
                parameter("ver", System.currentTimeMillis().toString())
                header(
                    HttpHeaders.Accept,
                    "text/html,application/xhtml+xml,application/xml;q=0.9,*/*;q=0.8",
                )
                header(HttpHeaders.Referrer, MAIN_PAGE_URL)
            }.bodyAsText()
    }

    suspend fun getInbox(
        at: String,
        page: Int,
        pageSize: Int,
    ): MailRegistryResponse =
        client
            .post("$BASE_API_URL/mail/registry") {
                mailHeaders(at)
                contentType(ContentType.Application.Json)
                setBody(
                    MailRegistryRequest(
                        filterContext =
                            MailFilterContext(
                                selectedData =
                                    listOf(
                                        MailFilter(
                                            filterId = "MailBox",
                                            filterValue = "Inbox",
                                            filterText = "Входящие",
                                        ),
                                    ),
                            ),
                        fields = listOf("author", "subject", "sent"),
                        page = page,
                        pageSize = pageSize,
                        search = null,
                        order = MailRegistryOrder(fieldId = "sent", ascending = false),
                    ),
                )
            }.body()

    private fun HttpRequestBuilder.mailHeaders(at: String) {
        header("at", at)
        header(HttpHeaders.Accept, "application/json, text/plain, */*")
        header(
            HttpHeaders.Referrer,
            "$MAILBOX_PAGE_URL?at=$at&ver=${System.currentTimeMillis()}",
        )
    }
}
