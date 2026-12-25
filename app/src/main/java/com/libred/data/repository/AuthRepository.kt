package com.libred.data.repository

import com.libred.data.error.AppError
import com.libred.data.error.AppException
import com.libred.data.error.apiCall
import com.libred.data.model.auth.AuthSession
import com.libred.data.model.school.SchoolForm
import com.libred.data.model.school.SchoolLevel
import com.libred.data.model.school.SchoolOption
import com.libred.data.model.school.SchoolSelection
import com.libred.data.network.AuthApi
import com.libred.data.network.DiaryApi
import com.libred.data.network.PasswordHasher
import com.libred.data.storage.AuthStorage
import com.libred.data.storage.PersistentCookiesStorage
import com.libred.data.storage.StoredAuth
import io.ktor.client.plugins.ClientRequestException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class AuthRepository(
    private val authApi: AuthApi,
    private val diaryApi: DiaryApi,
    private val storage: AuthStorage,
    private val cookiesStorage: PersistentCookiesStorage,
) {
    private val _sessionExpired = MutableStateFlow(false)
    val sessionExpired = _sessionExpired.asStateFlow()

    var session: AuthSession? = null
        private set

    var savedUsername: String? = null
        private set

    suspend fun restoreSession(): Boolean {
        val stored = storage.load() ?: return false

        savedUsername = stored.username

        if (stored.session.expiresAtMillis > System.currentTimeMillis()) {
            cookiesStorage.restore(stored.cookies)
            session = stored.session
            return true
        }

        cookiesStorage.restore(emptyList())

        return try {
            performLogin(
                username = stored.username,
                passHash = stored.passwordHash,
                passwordLength = stored.passwordLength,
                school = stored.school,
            )
            true
        } catch (e: CancellationException) {
            throw e
        } catch (e: AppException) {
            if (e.error == AppError.INVALID_CREDENTIALS) {
                storage.clear()
                cookiesStorage.restore(emptyList())
            }
            false
        } catch (e: Exception) {
            false
        }
    }

    suspend fun loadSchoolForm(): SchoolForm =
        normalizeForm(
            apiCall(AppError.SCHOOL_LOAD_FAILED) {
                authApi.getSchoolForm()
            },
        )

    suspend fun loadSchoolOptions(
        cacheVer: String,
        level: SchoolLevel,
        selected: Map<SchoolLevel, Int?>,
    ): List<SchoolOption> =
        apiCall(AppError.SCHOOL_OPTIONS_LOAD_FAILED) {
            authApi.getSchoolOptions(
                cacheVer = cacheVer,
                level = level,
                selected = selected,
            )
        }

    suspend fun login(
        username: String,
        password: String,
        school: SchoolSelection,
    ): AuthSession {
        cookiesStorage.restore(emptyList())

        return performLogin(
            username = username,
            passHash = PasswordHasher.passHash(password),
            passwordLength = password.length,
            school = school,
        )
    }

    private suspend fun performLogin(
        username: String,
        passHash: String,
        passwordLength: Int,
        school: SchoolSelection,
    ): AuthSession {
        session = null
        _sessionExpired.value = false

        val loginData =
            apiCall(AppError.INVALID_RESPONSE) {
                authApi.getLoginData()
            }

        val hashes =
            PasswordHasher.fromPassHash(
                passHash = passHash,
                passwordLength = passwordLength,
                salt = loginData.salt,
            )

        val response =
            try {
                apiCall(AppError.INVALID_RESPONSE) {
                    authApi.login(
                        username = username,
                        hashes = hashes,
                        loginData = loginData,
                        school = school,
                    )
                }
            } catch (e: AppException) {
                val cause = e.cause
                if (cause is ClientRequestException &&
                    cause.response.status.value in 400..499
                ) {
                    throw AppException(AppError.INVALID_CREDENTIALS, cause = cause)
                }
                throw e
            }

        val at =
            response.at?.takeIf { it.isNotBlank() }
                ?: throw AppException(
                    error = AppError.INVALID_CREDENTIALS,
                    serverMessage = response.errorMessage ?: response.message,
                )

        apiCall(AppError.SERVER_UNAVAILABLE) {
            authApi.openMainPage(at)
        }

        val page =
            apiCall(AppError.SERVER_UNAVAILABLE) {
                authApi.openDiaryPage(at)
            }

        val init =
            apiCall(AppError.SERVER_UNAVAILABLE) {
                diaryApi.getInit(at)
            }

        val student =
            init.students.firstOrNull { it.studentId == init.currentStudentId }
                ?: init.students.firstOrNull()
                ?: throw AppException(AppError.NO_STUDENTS)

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

        storage.save(
            StoredAuth(
                username = username,
                passwordHash = passHash,
                passwordLength = passwordLength,
                school = school,
                session = session,
                cookies = cookiesStorage.snapshot(),
            ),
        )

        savedUsername = username
        this.session = session

        return session
    }

    fun requireSession(): AuthSession =
        session ?: run {
            _sessionExpired.value = true
            throw SessionExpiredException()
        }

    fun expireSession() {
        if (session == null) {
            return
        }

        session = null
        storage.clear()
        cookiesStorage.restore(emptyList())
        _sessionExpired.value = true
    }

    fun consumeSessionExpired() {
        _sessionExpired.value = false
    }

    private fun normalizeForm(form: SchoolForm): SchoolForm {
        val options = mutableMapOf<SchoolLevel, List<SchoolOption>>()
        val selected = mutableMapOf<SchoolLevel, Int?>()
        var parentSelected = true

        SchoolLevel.entries.forEach { level ->
            if (!parentSelected) {
                options[level] = emptyList()
                selected[level] = null
                return@forEach
            }

            val levelOptions = form.options[level].orEmpty()
            val matched = form.selected[level]?.takeIf { id -> levelOptions.any { it.id == id } }
            val value = matched ?: levelOptions.singleOrNull()?.id

            options[level] = levelOptions
            selected[level] = value
            parentSelected = value != null
        }

        return form.copy(
            options = options,
            selected = selected,
        )
    }

    private companion object {
        const val DEFAULT_TIMEOUT_MILLIS = 3_600_000L
    }
}
