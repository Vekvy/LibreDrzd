package com.libred.data.repository

import com.libred.data.model.auth.AuthSession
import com.libred.data.model.school.SchoolSelection
import com.libred.data.network.AuthApi
import com.libred.data.network.DiaryApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class AuthRepository(
    private val authApi: AuthApi,
    private val diaryApi: DiaryApi,
    private val school: SchoolSelection = SchoolSelection.Placeholder,
) {
    private val _sessionExpired = MutableStateFlow(false)
    val sessionExpired = _sessionExpired.asStateFlow()

    var session: AuthSession? = null
        private set

    suspend fun login(
        username: String,
        password: String,
    ): AuthSession {
        session = null
        _sessionExpired.value = false

        val loginData = authApi.getLoginData()

        val response =
            authApi.login(
                username = username,
                password = password,
                loginData = loginData,
                school = school,
            )

        val tokenIssuedAt = System.currentTimeMillis()

        val at =
            response.at?.takeIf { it.isNotBlank() }
                ?: error(
                    response.errorMessage?.takeIf { it.isNotBlank() }
                        ?: "Login failed",
                )

        authApi.openMainPage(at)

        val page = authApi.openDiaryPage(at)
        val init = diaryApi.getInit(at)

        val student =
            init.students.firstOrNull { it.studentId == init.currentStudentId }
                ?: init.students.firstOrNull()
                ?: error("This account has no students")

        val timeoutMillis =
            response.timeOut?.takeIf { it > 0 }
                ?: DEFAULT_TIMEOUT_MILLIS

        val session =
            AuthSession(
                at = at,
                schoolId = page.schoolId,
                yearId = page.yearId,
                studentId = student.studentId,
                weekStart = init.weekStart,
                withLaAssigns = init.withLaAssigns,
                expiresAtMillis = System.currentTimeMillis() + timeoutMillis,
            )

        this.session = session

        return session
    }

    fun requireSession(): AuthSession =
        session ?: run {
            _sessionExpired.value = true
            throw SessionExpiredException()
        }

    fun expireSession() {
        session = null
        _sessionExpired.value = true
    }

    fun consumeSessionExpired() {
        _sessionExpired.value = false
    }

    private companion object {
        const val DEFAULT_TIMEOUT_MILLIS = 3_600_000L
    }
}
