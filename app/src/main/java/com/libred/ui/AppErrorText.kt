package com.libred.ui

import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.libred.R
import com.libred.data.error.AppError

@StringRes
fun AppError.messageRes(): Int =
    when (this) {
        AppError.INVALID_CREDENTIALS -> R.string.error_invalid_credentials
        AppError.SCHOOL_LOAD_FAILED -> R.string.error_school_load_failed
        AppError.SCHOOL_OPTIONS_LOAD_FAILED -> R.string.error_school_options_load_failed
        AppError.SCHOOL_SELECTION_REQUIRED -> R.string.error_school_selection_required
        AppError.NETWORK_UNAVAILABLE -> R.string.error_network_unavailable
        AppError.SERVER_UNAVAILABLE -> R.string.error_server_unavailable
        AppError.INVALID_RESPONSE -> R.string.error_invalid_response
        AppError.NO_STUDENTS -> R.string.error_no_students
        AppError.SESSION_EXPIRED -> R.string.error_session_expired
        AppError.DIARY_LOAD_FAILED -> R.string.error_diary_load_failed
        AppError.MAIL_LOAD_FAILED -> R.string.error_mail_load_failed
        AppError.ASSIGNMENT_LOAD_FAILED -> R.string.error_assignment_load_failed
        AppError.ATTACHMENT_LOAD_FAILED -> R.string.error_attachment_load_failed
        AppError.ATTACHMENT_SAVE_FAILED -> R.string.error_attachment_save_failed
        AppError.ATTACHMENT_PREVIEW_FAILED -> R.string.error_attachment_preview_failed
        AppError.ATTACHMENT_PERMISSION_REQUIRED -> R.string.error_attachment_permission_required
        AppError.UNKNOWN -> R.string.error_unknown
    }

@Composable
fun AppError.message(): String = stringResource(messageRes())
