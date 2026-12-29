package com.libred.ui.screens.diary

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.libred.data.error.AppError
import com.libred.data.error.AppException
import com.libred.data.model.diary.Assignment
import com.libred.data.model.diary.PastAssignment
import com.libred.data.repository.DiaryRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class DiaryViewModel(
    private val diaryRepository: DiaryRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(DiaryUiState(isLoading = true))
    val uiState = _uiState.asStateFlow()

    private var loadJob: Job? = null
    private var assignmentJob: Job? = null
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
