package com.libred.data.repository

import com.libred.data.error.AppError
import com.libred.data.error.AppException
import com.libred.data.error.toAppException
import com.libred.data.model.auth.AuthSession
import io.ktor.client.plugins.ClientRequestException
import io.ktor.http.HttpStatusCode
import kotlinx.coroutines.CancellationException

internal suspend fun <T> AuthRepository.withAuthorizedSession(
    fallbackError: AppError,
    block: suspend (AuthSession) -> T,
): T {
    var session = ensureSession()
    var refreshAttempts = 0

    while (true) {
        try {
            return block(session)
        } catch (e: CancellationException) {
            throw e
        } catch (e: AppException) {
            throw e
        } catch (e: ClientRequestException) {
            if (e.response.status == HttpStatusCode.Unauthorized) {
                if (refreshAttempts < MAX_REFRESH_ATTEMPTS) {
                    refreshAttempts++
                    session = refreshSession(failedSession = session)
                    continue
                }
                expireSessionIfCurrent(session)
                throw SessionExpiredException()
            }
            throw e.toAppException(fallbackError)
        } catch (e: Exception) {
            throw e.toAppException(fallbackError)
        }
    }
}

private const val MAX_REFRESH_ATTEMPTS = 2
