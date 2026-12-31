package com.libred.data.network

import com.libred.data.model.diary.AssignmentInfo
import com.libred.data.model.diary.DiaryAttachmentGroup
import com.libred.data.model.diary.DiaryAttachmentsRequest
import com.libred.data.model.diary.DiaryInit
import com.libred.data.model.diary.DiaryWeek
import com.libred.data.model.diary.PastAssignment
import com.libred.data.network.ApiConfig.DIARY_DOWNLOAD_ATTACHMENT
import com.libred.data.network.ApiConfig.DIARY_GET_ASSIGNS
import com.libred.data.network.ApiConfig.DIARY_GET_ATTACHMENTS
import com.libred.data.network.ApiConfig.DIARY_INIT_URL
import com.libred.data.network.ApiConfig.DIARY_PAGE_URL
import com.libred.data.network.ApiConfig.DIARY_PAST_MANDATORY_URL
import com.libred.data.network.ApiConfig.GET_DIARY_URL
import io.ktor.client.HttpClient
import io.ktor.client.call.body
import io.ktor.client.request.HttpRequestBuilder
import io.ktor.client.request.get
import io.ktor.client.request.header
import io.ktor.client.request.parameter
import io.ktor.client.request.post
import io.ktor.client.request.setBody
import io.ktor.http.ContentType
import io.ktor.http.HttpHeaders
import io.ktor.http.contentType

class DiaryApi(
    private val client: HttpClient,
) {
    data class AttachmentDownload(
        val bytes: ByteArray,
        val contentType: String?,
        val contentDisposition: String?,
    )

    suspend fun getInit(at: String): DiaryInit =
        client
            .get(DIARY_INIT_URL) {
                diaryHeaders(at)
            }.body()

    suspend fun getDiary(
        at: String,
        schoolId: Int,
        studentId: Int,
        yearId: Int,
        weekStart: String,
        weekEnd: String,
        withLaAssigns: Boolean,
    ): DiaryWeek =
        client
            .get(GET_DIARY_URL) {
                diaryHeaders(at)
                parameter("schoolId", schoolId)
                parameter("studentId", studentId)
                parameter("yearId", yearId)
                parameter("weekStart", weekStart)
                parameter("weekEnd", weekEnd)
                parameter("withLaAssigns", withLaAssigns)
                parameter("vers", System.currentTimeMillis())
            }.body()

    suspend fun getPastMandatory(
        at: String,
        schoolId: Int,
        studentId: Int,
        yearId: Int,
        weekStart: String,
        weekEnd: String,
    ): List<PastAssignment> =
        client
            .get(DIARY_PAST_MANDATORY_URL) {
                diaryHeaders(at)
                parameter("schoolId", schoolId)
                parameter("studentId", studentId)
                parameter("yearId", yearId)
                parameter("weekStart", weekStart)
                parameter("weekEnd", weekEnd)
            }.body()

    suspend fun getAttachments(
        at: String,
        studentId: Int,
        assignmentIds: List<Int>,
    ): List<DiaryAttachmentGroup> =
        client
            .post(DIARY_GET_ATTACHMENTS) {
                diaryHeaders(at)
                parameter("studentId", studentId)
                contentType(ContentType.Application.Json)
                setBody(DiaryAttachmentsRequest(assignmentIds))
            }.body()

    suspend fun getAssignment(
        at: String,
        studentId: Int,
        assignmentId: Int,
    ): AssignmentInfo =
        client
            .get(DIARY_GET_ASSIGNS(assignmentId)) {
                diaryHeaders(at)
                parameter("studentId", studentId)
            }.body()

    suspend fun downloadAttachment(
        at: String,
        attachmentId: Int,
    ): AttachmentDownload {
        val response =
            client.get(DIARY_DOWNLOAD_ATTACHMENT(attachmentId)) {
                header("at", at)
                header(HttpHeaders.Accept, "*/*")
                header(HttpHeaders.Referrer, DIARY_PAGE_URL)
            }

        return AttachmentDownload(
            bytes = response.body(),
            contentType = response.headers[HttpHeaders.ContentType],
            contentDisposition = response.headers[HttpHeaders.ContentDisposition],
        )
    }

    private fun HttpRequestBuilder.diaryHeaders(at: String) {
        header("at", at)
        header(HttpHeaders.Accept, "application/json, text/plain, */*")
        header(HttpHeaders.Referrer, DIARY_PAGE_URL)
    }
}
