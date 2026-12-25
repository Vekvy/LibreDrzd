package com.libred.ui.screens.diary

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.libred.data.error.AppError
import com.libred.data.error.AppException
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

    init {
        refresh()
    }

    fun refresh() {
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
                    val data = diaryRepository.loadDiary()

                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            data = data,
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
