package com.libred.ui.screens.diary

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.libred.data.error.AppError
import com.libred.data.error.AppException
import com.libred.data.model.diary.Assignment
import com.libred.data.model.diary.DiaryAttachment
import com.libred.data.model.diary.PastAssignment
import com.libred.data.repository.DiaryRepository
import com.libred.data.storage.AttachmentStore
import com.libred.data.storage.displayName
import com.libred.data.storage.mimeType
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

class DiaryViewModel(
    private val diaryRepository: DiaryRepository,
    private val attachmentStore: AttachmentStore,
) : ViewModel() {
    private val _uiState = MutableStateFlow(DiaryUiState(isLoading = true))
    val uiState = _uiState.asStateFlow()

    private var loadJob: Job? = null
    private var assignmentJob: Job? = null
    private var attachmentJob: Job? = null
    private var weekOffset = 0

    init {
        refresh()
    }

    fun refresh() {
        loadDiary(weekOffset)
    }

    fun previousWeek() {
        loadDiary(weekOffset - 1)
    }

    fun nextWeek() {
        loadDiary(weekOffset + 1)
    }

    fun goToCurrentWeek() {
        if (weekOffset == 0) {
            return
        }

        loadDiary(0)
    }

    fun openAssignment(
        assignment: Assignment,
        subjectName: String,
    ) {
        openAssignment(
            assignmentId = assignment.id,
            name = assignment.assignmentName,
            subject = subjectName,
            mark = assignment.mark?.mark,
            typeId = assignment.typeId,
        )
    }

    fun openAssignment(assignment: PastAssignment) {
        openAssignment(
            assignmentId = assignment.id,
            name = assignment.assignmentName,
            subject = assignment.subjectName,
            mark = null,
            typeId = assignment.typeId,
        )
    }

    fun retryAssignment() {
        val dialog = _uiState.value.assignmentDialog ?: return
        loadAssignment(dialog.assignmentId)
    }

    fun dismissAssignment() {
        assignmentJob?.cancel()
        assignmentJob = null
        _uiState.update { it.copy(assignmentDialog = null) }
    }

    fun openAttachments(attachments: List<DiaryAttachment>) {
        val uniqueAttachments =
            attachments.distinctBy { attachment ->
                listOf(attachment.id, attachment.name, attachment.originalFileName)
            }
        if (uniqueAttachments.isEmpty()) {
            return
        }

        attachmentJob?.cancel()
        _uiState.update {
            it.copy(
                attachmentDialog = AttachmentDialogState(attachments = uniqueAttachments),
                attachmentPreview = null,
            )
        }
    }

    fun dismissAttachments() {
        attachmentJob?.cancel()
        attachmentJob = null
        _uiState.update {
            it.copy(
                attachmentDialog = null,
                attachmentPreview = null,
            )
        }
    }

    fun dismissAttachmentPreview() {
        _uiState.update { it.copy(attachmentPreview = null) }
    }

    fun reportAttachmentPermissionDenied() {
        updateAttachmentDialog { dialog ->
            dialog.copy(
                activeAttachmentId = null,
                activeAction = null,
                notice = AttachmentNotice.Error(AppError.ATTACHMENT_PERMISSION_REQUIRED),
            )
        }
    }

    fun consumeAttachmentNotice() {
        updateAttachmentDialog { dialog -> dialog.copy(notice = null) }
    }

    fun downloadAttachment(attachment: DiaryAttachment) {
        val dialog = _uiState.value.attachmentDialog ?: return
        if (dialog.activeAttachmentId != null) {
            return
        }

        startAttachmentAction(attachment.id, AttachmentAction.DOWNLOAD)
        attachmentJob =
            viewModelScope.launch {
                val payload =
                    try {
                        diaryRepository.loadAttachment(attachment.id)
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: AppException) {
                        finishAttachmentError(attachment.id, e.error)
                        return@launch
                    } catch (_: Exception) {
                        finishAttachmentError(attachment.id, AppError.ATTACHMENT_LOAD_FAILED)
                        return@launch
                    }

                val mimeType =
                    payload.contentType
                        ?.substringBefore(';')
                        ?.trim()
                        ?.takeIf { it.isNotBlank() }
                        ?: attachment.mimeType()

                try {
                    val location =
                        attachmentStore.saveToDownloads(
                            attachment = attachment,
                            mimeType = mimeType,
                            bytes = payload.bytes,
                        )
                    finishAttachmentSuccess(
                        attachmentId = attachment.id,
                        notice = AttachmentNotice.Saved(location),
                    )
                } catch (e: CancellationException) {
                    throw e
                } catch (_: SecurityException) {
                    finishAttachmentError(
                        attachment.id,
                        AppError.ATTACHMENT_PERMISSION_REQUIRED,
                    )
                } catch (_: Exception) {
                    finishAttachmentError(attachment.id, AppError.ATTACHMENT_SAVE_FAILED)
                }
            }
    }

    fun previewAttachment(attachment: DiaryAttachment) {
        val dialog = _uiState.value.attachmentDialog ?: return
        if (dialog.activeAttachmentId != null) {
            return
        }

        startAttachmentAction(attachment.id, AttachmentAction.PREVIEW)
        attachmentJob =
            viewModelScope.launch {
                val payload =
                    try {
                        diaryRepository.loadAttachment(attachment.id)
                    } catch (e: CancellationException) {
                        throw e
                    } catch (e: AppException) {
                        finishAttachmentError(attachment.id, e.error)
                        return@launch
                    } catch (_: Exception) {
                        finishAttachmentError(attachment.id, AppError.ATTACHMENT_LOAD_FAILED)
                        return@launch
                    }

                val mimeType =
                    payload.contentType
                        ?.substringBefore(';')
                        ?.trim()
                        ?.takeIf { it.isNotBlank() }
                        ?: attachment.mimeType()

                val file =
                    try {
                        attachmentStore.savePreview(attachment, payload.bytes)
                    } catch (e: CancellationException) {
                        throw e
                    } catch (_: Exception) {
                        finishAttachmentError(attachment.id, AppError.ATTACHMENT_PREVIEW_FAILED)
                        return@launch
                    }

                if (mimeType?.startsWith("image/") == true) {
                    val bitmap =
                        withContext(Dispatchers.IO) {
                            attachmentStore.decodePreviewBitmap(file)
                        }
                    if (bitmap != null) {
                        finishAttachmentSuccess(
                            attachmentId = attachment.id,
                            notice = null,
                            preview =
                                AttachmentPreviewState(
                                    name = attachment.displayName(),
                                    bitmap = bitmap,
                                ),
                        )
                        return@launch
                    }
                }

                val opened = attachmentStore.openExternally(file, mimeType)
                if (opened) {
                    finishAttachmentSuccess(
                        attachmentId = attachment.id,
                        notice = null,
                    )
                } else {
                    finishAttachmentError(
                        attachment.id,
                        AppError.ATTACHMENT_PREVIEW_FAILED,
                    )
                }
            }
    }

    private fun startAttachmentAction(
        attachmentId: Int,
        action: AttachmentAction,
    ) {
        updateAttachmentDialog { dialog ->
            dialog.copy(
                activeAttachmentId = attachmentId,
                activeAction = action,
                notice = null,
            )
        }
    }

    private fun finishAttachmentSuccess(
        attachmentId: Int,
        notice: AttachmentNotice?,
        preview: AttachmentPreviewState? = null,
    ) {
        updateAttachmentDialog { dialog ->
            if (dialog.activeAttachmentId != attachmentId) {
                dialog
            } else {
                dialog.copy(
                    activeAttachmentId = null,
                    activeAction = null,
                    notice = notice,
                )
            }
        }
        if (preview != null) {
            _uiState.update { it.copy(attachmentPreview = preview) }
        }
    }

    private fun finishAttachmentError(
        attachmentId: Int?,
        error: AppError,
    ) {
        updateAttachmentDialog { dialog ->
            if (attachmentId != null &&
                dialog.activeAttachmentId != null &&
                dialog.activeAttachmentId != attachmentId
            ) {
                dialog
            } else {
                dialog.copy(
                    activeAttachmentId = null,
                    activeAction = null,
                    notice = AttachmentNotice.Error(error),
                )
            }
        }
    }

    private fun updateAttachmentDialog(transform: (AttachmentDialogState) -> AttachmentDialogState) {
        _uiState.update { state ->
            val dialog = state.attachmentDialog ?: return@update state
            state.copy(attachmentDialog = transform(dialog))
        }
    }

    private fun openAssignment(
        assignmentId: Int,
        name: String,
        subject: String,
        mark: Int?,
        typeId: Int,
    ) {
        if (assignmentId <= 0) {
            return
        }

        assignmentJob?.cancel()
        _uiState.update {
            it.copy(
                assignmentDialog =
                    AssignmentDialogState(
                        assignmentId = assignmentId,
                        fallbackName = name,
                        fallbackSubject = subject,
                        mark = mark,
                        typeId = typeId,
                    ),
            )
        }
        loadAssignment(assignmentId)
    }

    private fun loadAssignment(assignmentId: Int) {
        assignmentJob?.cancel()
        _uiState.update { state ->
            val dialog = state.assignmentDialog ?: return@update state

            state.copy(
                assignmentDialog =
                    dialog.copy(
                        isLoading = true,
                        error = null,
                    ),
            )
        }

        assignmentJob =
            viewModelScope.launch {
                try {
                    val info = diaryRepository.loadAssignment(assignmentId)

                    _uiState.update { state ->
                        val dialog = state.assignmentDialog ?: return@update state
                        if (dialog.assignmentId != assignmentId) {
                            return@update state
                        }

                        state.copy(
                            assignmentDialog =
                                dialog.copy(
                                    isLoading = false,
                                    info = info,
                                    error = null,
                                ),
                        )
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: AppException) {
                    updateAssignmentError(assignmentId, e.error)
                } catch (_: Exception) {
                    updateAssignmentError(assignmentId, AppError.ASSIGNMENT_LOAD_FAILED)
                }
            }
    }

    private fun updateAssignmentError(
        assignmentId: Int,
        error: AppError,
    ) {
        _uiState.update { state ->
            val dialog = state.assignmentDialog ?: return@update state
            if (dialog.assignmentId != assignmentId) {
                return@update state
            }

            state.copy(
                assignmentDialog =
                    dialog.copy(
                        isLoading = false,
                        error = error,
                    ),
            )
        }
    }

    private fun loadDiary(offset: Int) {
        loadJob?.cancel()

        _uiState.update {
            it.copy(
                isLoading = true,
                error = null,
            )
        }

        loadJob =
            viewModelScope.launch {
                try {
                    val data = diaryRepository.loadDiary(offset)
                    weekOffset = offset

                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            data = data,
                            isCurrentWeek = offset == 0,
                        )
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: AppException) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = e.error,
                        )
                    }
                } catch (e: Exception) {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            error = AppError.DIARY_LOAD_FAILED,
                        )
                    }
                }
            }
    }
}
