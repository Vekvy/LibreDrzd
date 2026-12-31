package com.libred.ui.screens.diary

import android.graphics.Bitmap
import com.libred.data.error.AppError
import com.libred.data.model.diary.AssignmentInfo
import com.libred.data.model.diary.DiaryAttachment
import com.libred.data.model.diary.DiaryData

data class DiaryUiState(
    val isLoading: Boolean = false,
    val data: DiaryData? = null,
    val error: AppError? = null,
    val isCurrentWeek: Boolean = true,
    val assignmentDialog: AssignmentDialogState? = null,
    val attachmentDialog: AttachmentDialogState? = null,
    val attachmentPreview: AttachmentPreviewState? = null,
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

data class AttachmentDialogState(
    val attachments: List<DiaryAttachment>,
    val activeAttachmentId: Int? = null,
    val activeAction: AttachmentAction? = null,
    val notice: AttachmentNotice? = null,
)

enum class AttachmentAction {
    PREVIEW,
    DOWNLOAD,
}

sealed interface AttachmentNotice {
    data class Saved(
        val location: String,
    ) : AttachmentNotice

    data class Error(
        val error: AppError,
    ) : AttachmentNotice
}

data class AttachmentPreviewState(
    val name: String,
    val bitmap: Bitmap,
)
