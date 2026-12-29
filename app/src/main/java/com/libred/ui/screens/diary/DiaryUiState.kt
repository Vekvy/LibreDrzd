package com.libred.ui.screens.diary

import com.libred.data.error.AppError
import com.libred.data.model.diary.AssignmentInfo
import com.libred.data.model.diary.DiaryData

data class DiaryUiState(
    val isLoading: Boolean = false,
    val data: DiaryData? = null,
    val error: AppError? = null,
    val isCurrentWeek: Boolean = true,
    val assignmentDialog: AssignmentDialogState? = null,
)

data class AssignmentDialogState(
    val assignmentId: Int,
    val fallbackName: String,
    val fallbackSubject: String,
    val mark: Int? = null,
    val typeId: Int = 0,
    val isLoading: Boolean = true,
    val info: AssignmentInfo? = null,
    val error: AppError? = null,
)
