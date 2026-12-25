package com.libred.ui.screens.diary

import com.libred.data.error.AppError
import com.libred.data.model.diary.DiaryData

data class DiaryUiState(
    val isLoading: Boolean = false,
    val data: DiaryData? = null,
    val error: AppError? = null,
)
