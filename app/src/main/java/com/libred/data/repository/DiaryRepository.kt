package com.libred.data.repository

import com.libred.data.error.AppError
import com.libred.data.error.AppException
import com.libred.data.error.toAppException
import com.libred.data.model.diary.DiaryData
import com.libred.data.network.DiaryApi
import io.ktor.client.plugins.ClientRequestException
import io.ktor.http.HttpStatusCode
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.temporal.TemporalAdjusters
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.coroutineScope

class DiaryRepository(
    private val diaryApi: DiaryApi,
    private val authRepository: AuthRepository,
) {
    suspend fun loadDiary(): DiaryData {
        val session = authRepository.requireSession()

        if (System.currentTimeMillis() >= session.expiresAtMillis) {
            authRepository.expireSession()
            throw SessionExpiredException()
        }

        val weekStart = DiaryWeekDate.startOfWeek(session.weekStart)
        val weekEnd = weekStart.plusDays(6)

        try {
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
        } catch (e: CancellationException) {
            throw e
        } catch (e: AppException) {
            throw e
        } catch (e: ClientRequestException) {
            if (e.response.status == HttpStatusCode.Unauthorized) {
                authRepository.expireSession()
                throw SessionExpiredException()
            }

            throw e.toAppException(AppError.DIARY_LOAD_FAILED)
        } catch (e: Exception) {
            throw e.toAppException(AppError.DIARY_LOAD_FAILED)
        }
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
