package com.libred.data.repository

import com.libred.data.error.AppError
import com.libred.data.model.auth.AuthSession
import com.libred.data.model.diary.AssignmentInfo
import com.libred.data.model.diary.DiaryData
import com.libred.data.network.DiaryApi
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope

class DiaryRepository(
    private val diaryApi: DiaryApi,
    private val authRepository: AuthRepository,
) {
    suspend fun loadDiary(weekOffset: Int = 0): DiaryData =
        authRepository.withAuthorizedSession(AppError.DIARY_LOAD_FAILED) { session ->
            loadDiaryOnce(session, weekOffset)
        }

    suspend fun loadAssignment(assignmentId: Int): AssignmentInfo =
        authRepository.withAuthorizedSession(AppError.ASSIGNMENT_LOAD_FAILED) { session ->
            diaryApi.getAssignment(
                at = session.at,
                studentId = session.studentId,
                assignmentId = assignmentId,
            )
        }

    suspend fun loadAttachment(attachmentId: Int): DiaryApi.AttachmentDownload =
        authRepository.withAuthorizedSession(AppError.ATTACHMENT_LOAD_FAILED) { session ->
            diaryApi.downloadAttachment(
                at = session.at,
                attachmentId = attachmentId,
            )
        }

    private suspend fun loadDiaryOnce(
        session: AuthSession,
        weekOffset: Int,
    ): DiaryData {
        val weekStart =
            DiaryWeekDate
                .startOfWeek(session.weekStart)
                .plusWeeks(weekOffset.toLong())
        val weekEnd = weekStart.plusDays(6)

        val (week, pastMandatory) =
            coroutineScope {
                val weekDeferred =
                    async {
                        diaryApi.getDiary(
                            at = session.at,
                            schoolId = session.schoolId,
                            studentId = session.studentId,
                            yearId = session.yearId,
                            weekStart = weekStart.toString(),
                            weekEnd = weekEnd.toString(),
                            withLaAssigns = session.withLaAssigns,
                        )
                    }

                val pastMandatoryDeferred =
                    async {
                        diaryApi.getPastMandatory(
                            at = session.at,
                            schoolId = session.schoolId,
                            studentId = session.studentId,
                            yearId = session.yearId,
                            weekStart = weekStart.toString(),
                            weekEnd = weekEnd.toString(),
                        )
                    }

                weekDeferred.await() to pastMandatoryDeferred.await()
            }

        val assignmentIds =
            week.weekDays
                .flatMap { day -> day.lessons }
                .flatMap { lesson -> lesson.assignments }
                .map { assignment -> assignment.id }
                .distinct()

        val attachments =
            if (assignmentIds.isEmpty()) {
                emptyMap()
            } else {
                diaryApi
                    .getAttachments(
                        at = session.at,
                        studentId = session.studentId,
                        assignmentIds = assignmentIds,
                    ).associate { group ->
                        group.assignmentId to (group.attachments + group.answerFiles)
                    }
            }

        return DiaryData(
            week = week,
            pastMandatory = pastMandatory,
            attachments = attachments,
        )
    }
}

object DiaryWeekDate {
    fun startOfWeek(isoDateTime: String): LocalDate {
        val date = LocalDate.parse(isoDateTime.take(10))

        val effectiveDate =
            if (date.dayOfWeek == DayOfWeek.SUNDAY) {
                date.plusDays(1)
            } else {
                date
            }

        return effectiveDate.with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
    }
}
