package com.libred.data.error

import io.ktor.client.call.NoTransformationFoundException
import io.ktor.client.network.sockets.ConnectTimeoutException
import io.ktor.client.plugins.HttpRequestTimeoutException
import io.ktor.client.plugins.ResponseException
import io.ktor.network.sockets.SocketTimeoutException
import io.ktor.serialization.ContentConvertException
import io.ktor.serialization.JsonConvertException
import java.io.IOException
import kotlinx.coroutines.CancellationException
import kotlinx.serialization.SerializationException

enum class AppError {
    INVALID_CREDENTIALS,
    SCHOOL_LOAD_FAILED,
    SCHOOL_OPTIONS_LOAD_FAILED,
    SCHOOL_SELECTION_REQUIRED,
    NETWORK_UNAVAILABLE,
    SERVER_UNAVAILABLE,
    INVALID_RESPONSE,
    NO_STUDENTS,
    SESSION_EXPIRED,
    DIARY_LOAD_FAILED,
    MAIL_LOAD_FAILED,
    ASSIGNMENT_LOAD_FAILED,
    ATTACHMENT_LOAD_FAILED,
    ATTACHMENT_SAVE_FAILED,
    ATTACHMENT_PREVIEW_FAILED,
    ATTACHMENT_PERMISSION_REQUIRED,
    UNKNOWN,
}

open class AppException(
    val error: AppError,
    val serverMessage: String? = null,
    cause: Throwable? = null,
) : Exception(serverMessage ?: error.name, cause)

fun Throwable.toAppException(
    fallback: AppError = AppError.UNKNOWN,
    serverMessage: String? = null,
): AppException =
    when (this) {
        is AppException -> this

        is HttpRequestTimeoutException,
        is ConnectTimeoutException,
        is SocketTimeoutException,
        is IOException,
        -> AppException(AppError.NETWORK_UNAVAILABLE, cause = this)

        is SerializationException,
        is ContentConvertException,
        is JsonConvertException,
        is NoTransformationFoundException,
        -> AppException(AppError.INVALID_RESPONSE, cause = this)

        is ResponseException -> AppException(AppError.SERVER_UNAVAILABLE, cause = this)

        else -> AppException(fallback, serverMessage, this)
    }

suspend fun <T> apiCall(
    fallback: AppError,
    block: suspend () -> T,
): T =
    try {
        block()
    } catch (e: CancellationException) {
        throw e
    } catch (e: AppException) {
        throw e
    } catch (e: Exception) {
        throw e.toAppException(fallback)
    }
