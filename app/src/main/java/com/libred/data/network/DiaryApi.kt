package com.libred.data.network

import com.libred.data.model.diary.AssignmentInfo
import com.libred.data.model.diary.DiaryAttachmentGroup
import com.libred.data.model.diary.DiaryAttachmentsRequest
import com.libred.data.model.diary.DiaryInit
import com.libred.data.model.diary.DiaryWeek
import com.libred.data.model.diary.PastAssignment
import com.libred.data.network.ApiConfig.BASE_API_URL
import com.libred.data.network.ApiConfig.DIARY_PAGE_URL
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
    suspend fun getInit(at: String): DiaryInit =
        client
            .get("$BASE_API_URL/student/diary/init") {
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
            .get("$BASE_API_URL/student/diary") {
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
            .get("$BASE_API_URL/student/diary/pastMandatory") {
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
            .post("$BASE_API_URL/student/diary/get-attachments") {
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
            .get("$BASE_API_URL/student/diary/assigns/$assignmentId") {
                diaryHeaders(at)
                parameter("studentId", studentId)
            }.body()

    private fun HttpRequestBuilder.diaryHeaders(at: String) {
        header("at", at)
        header(HttpHeaders.Accept, "application/json, text/plain, */*")
        header(HttpHeaders.Referrer, DIARY_PAGE_URL)
    }
}
