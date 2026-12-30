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
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

sealed interface SessionRestoreResult {
    data object Restored : SessionRestoreResult

    data object NoSession : SessionRestoreResult

    data class Unavailable(
        val error: AppError,
    ) : SessionRestoreResult
}

class AuthRepository(
    private val authApi: AuthApi,
    private val diaryApi: DiaryApi,
    private val storage: AuthStorage,
    private val cookiesStorage: PersistentCookiesStorage,
) {
    private val _sessionExpired = MutableStateFlow(false)
    val sessionExpired = _sessionExpired.asStateFlow()

    @Volatile
    var session: AuthSession? = null
        private set

    @Volatile
    var savedUsername: String? = null
        private set

    private val authMutex = Mutex()
    private val stateLock = Any()
    private var authEpoch = 0L

    val studentName: String?
        get() =
            session?.let { current ->
                current.studentName.takeIf { it.isNotBlank() }
                    ?: savedUsername?.takeIf { it.isNotBlank() }
            }

    fun hasStoredAuth(): Boolean = storage.hasStoredAuth()

    suspend fun restoreSession(): SessionRestoreResult =
        authMutex.withLock {
            val stored = storage.load() ?: return@withLock SessionRestoreResult.NoSession

            synchronized(stateLock) {
                savedUsername = stored.username
            }

            if (stored.session.expiresAtMillis > System.currentTimeMillis()) {
                synchronized(stateLock) {
                    cookiesStorage.restore(stored.cookies)
                    session = stored.session
                    _sessionExpired.value = false
                }
                return@withLock SessionRestoreResult.Restored
            }

            synchronized(stateLock) {
                cookiesStorage.restore(emptyList())
            }

            val expectedEpoch = currentEpoch()

            try {
                performLoginInternal(
                    username = stored.username,
                    passHash = stored.passwordHash,
                    passwordLength = stored.passwordLength,
                    school = stored.school,
                    expectedEpoch = expectedEpoch,
                )
                SessionRestoreResult.Restored
            } catch (e: CancellationException) {
                throw e
            } catch (e: AppException) {
                if (e.error == AppError.INVALID_CREDENTIALS) {
                    invalidateSession(clearCredentials = true)
                    SessionRestoreResult.NoSession
                } else {
                    SessionRestoreResult.Unavailable(e.error)
                }
            } catch (e: Exception) {
                SessionRestoreResult.Unavailable(AppError.UNKNOWN)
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
    ): AuthSession =
        authMutex.withLock {
            val expectedEpoch = currentEpoch()
            synchronized(stateLock) {
                cookiesStorage.restore(emptyList())
            }

            performLoginInternal(
                username = username,
                passHash = PasswordHasher.passHash(password),
                passwordLength = password.length,
                school = school,
                expectedEpoch = expectedEpoch,
            )
        }

    private suspend fun performLoginInternal(
        username: String,
        passHash: String,
        passwordLength: Int,
        school: SchoolSelection,
        expectedEpoch: Long,
    ): AuthSession {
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

        val newSession =
            AuthSession(
                at = at,
                schoolId = page.schoolId,
                yearId = page.yearId,
                studentId = student.studentId,
                weekStart = init.weekStart,
                withLaAssigns = init.withLaAssigns,
                expiresAtMillis = System.currentTimeMillis() + timeoutMillis,
                studentName = student.nickName,
            )

        val committed =
            synchronized(stateLock) {
                if (authEpoch != expectedEpoch) {
                    false
                } else {
                    storage.save(
                        StoredAuth(
                            username = username,
                            passwordHash = passHash,
                            passwordLength = passwordLength,
                            school = school,
                            session = newSession,
                            cookies = cookiesStorage.snapshot(),
                        ),
                    )
                    savedUsername = username
                    session = newSession
                    _sessionExpired.value = false
                    true
                }
            }

        if (!committed) {
            synchronized(stateLock) {
                cookiesStorage.restore(emptyList())
            }
            throw SessionExpiredException()
        }

        return newSession
    }

    suspend fun ensureSession(): AuthSession {
        val current = session
        if (current != null && System.currentTimeMillis() < current.expiresAtMillis) {
            return current
        }

        return refreshSession()
    }

    suspend fun refreshSession(
        force: Boolean = false,
        failedSession: AuthSession? = null,
    ): AuthSession =
        authMutex.withLock {
            val current = session
            if (failedSession != null) {
                if (current != null &&
                    current !== failedSession &&
                    System.currentTimeMillis() < current.expiresAtMillis
                ) {
                    return@withLock current
                }
            } else if (!force &&
                current != null &&
                System.currentTimeMillis() < current.expiresAtMillis
            ) {
                return@withLock current
            }

            val stored = storage.load()
            if (stored == null) {
                invalidateSession(clearCredentials = false)
                throw SessionExpiredException()
            }

            val previousCookies =
                synchronized(stateLock) {
                    cookiesStorage.snapshot()
                }
            synchronized(stateLock) {
                cookiesStorage.restore(emptyList())
            }
            val expectedEpoch = currentEpoch()

            try {
                performLoginInternal(
                    username = stored.username,
                    passHash = stored.passwordHash,
                    passwordLength = stored.passwordLength,
                    school = stored.school,
                    expectedEpoch = expectedEpoch,
                )
            } catch (e: CancellationException) {
                restoreCookiesIfEpochMatches(previousCookies, expectedEpoch)
                throw e
            } catch (e: AppException) {
                if (e.error == AppError.INVALID_CREDENTIALS) {
                    invalidateSession(clearCredentials = true)
                    throw SessionExpiredException()
                }
                restoreCookiesIfEpochMatches(previousCookies, expectedEpoch)
                throw e
            } catch (e: Exception) {
                restoreCookiesIfEpochMatches(previousCookies, expectedEpoch)
                throw e
            }
        }

    fun expireSession() {
        synchronized(stateLock) {
            invalidateSessionLocked(clearCredentials = true)
            _sessionExpired.value = true
        }
    }

    fun expireSessionIfCurrent(failedSession: AuthSession): Boolean =
        synchronized(stateLock) {
            val current = session ?: return@synchronized false
            if (current !== failedSession) {
                return@synchronized false
            }

            invalidateSessionLocked(clearCredentials = true)
            true
        }

    fun consumeSessionExpired() {
        synchronized(stateLock) {
            _sessionExpired.value = false
        }
    }

    private fun currentEpoch(): Long =
        synchronized(stateLock) {
            authEpoch
        }

    private fun restoreCookiesIfEpochMatches(
        cookies: List<String>,
        expectedEpoch: Long,
    ) {
        synchronized(stateLock) {
            if (authEpoch == expectedEpoch) {
                cookiesStorage.restore(cookies)
            }
        }
    }

    private fun invalidateSession(clearCredentials: Boolean) {
        synchronized(stateLock) {
            invalidateSessionLocked(clearCredentials)
        }
    }

    private fun invalidateSessionLocked(clearCredentials: Boolean) {
        val hadSession = session != null
        authEpoch++
        session = null
        if (clearCredentials) {
            storage.clear()
        }
        cookiesStorage.restore(emptyList())
        if (hadSession) {
            _sessionExpired.value = true
        }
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
