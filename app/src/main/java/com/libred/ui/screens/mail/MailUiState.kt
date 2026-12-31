package com.libred.ui.screens.mail

import com.libred.data.error.AppError
import com.libred.data.model.mail.MailMessage

data class MailUiState(
    val isLoading: Boolean = false,
    val hasLoaded: Boolean = false,
    val messages: List<MailMessage> = emptyList(),
    val error: AppError? = null,
    val isLoadingMore: Boolean = false,
    val loadMoreError: AppError? = null,
    val hasMore: Boolean = false,
)
