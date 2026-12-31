package com.libred.ui.screens.mail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.libred.data.error.AppError
import com.libred.data.error.AppException
import com.libred.data.model.mail.MailRegistryResponse
import com.libred.data.repository.MailRepository
import com.libred.data.settings.SettingsRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class MailViewModel(
    private val mailRepository: MailRepository,
    private val settingsRepository: SettingsRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(MailUiState(isLoading = true))
    val uiState = _uiState.asStateFlow()

    private var loadJob: Job? = null
    private var loadMoreJob: Job? = null
    private var currentPage = 0

    init {
        refresh()
    }

    fun refresh() {
        loadJob?.cancel()
        loadMoreJob?.cancel()
        loadMoreJob = null
        currentPage = 0
        _uiState.value = MailUiState(isLoading = true)

        loadJob =
            viewModelScope.launch {
                try {
                    val response =
                        mailRepository.loadInbox(page = 1, pageSize = pageSize)
                    val messages = response.rows.distinctBy { it.id }
                    currentPage = 1

                    _uiState.value =
                        MailUiState(
                            hasLoaded = true,
                            messages = messages,
                            hasMore = hasMore(response, messages.size),
                        )
                } catch (e: CancellationException) {
                    throw e
                } catch (e: AppException) {
                    _uiState.value =
                        MailUiState(
                            hasLoaded = true,
                            error = e.error,
                        )
                } catch (_: Exception) {
                    _uiState.value =
                        MailUiState(
                            hasLoaded = true,
                            error = AppError.MAIL_LOAD_FAILED,
                        )
                }
            }
    }

    fun loadNextPage() {
        val state = _uiState.value
        if (!state.hasLoaded ||
            state.isLoading ||
            state.isLoadingMore ||
            !state.hasMore ||
            state.loadMoreError != null
        ) {
            return
        }

        loadNextPage(currentPage + 1)
    }

    fun retryLoadMore() {
        val state = _uiState.value
        if (!state.hasLoaded ||
            state.isLoading ||
            state.isLoadingMore ||
            !state.hasMore
        ) {
            return
        }

        _uiState.update { it.copy(loadMoreError = null) }
        loadNextPage(currentPage + 1)
    }

    private fun loadNextPage(page: Int) {
        loadMoreJob?.cancel()
        _uiState.update {
            it.copy(
                isLoadingMore = true,
                loadMoreError = null,
            )
        }

        loadMoreJob =
            viewModelScope.launch {
                try {
                    val response =
                        mailRepository.loadInbox(page = page, pageSize = pageSize)

                    _uiState.update { state ->
                        val messages =
                            (state.messages + response.rows).distinctBy { message -> message.id }

                        state.copy(
                            messages = messages,
                            isLoadingMore = false,
                            loadMoreError = null,
                            hasMore = hasMore(response, messages.size),
                        )
                    }
                    currentPage = page
                } catch (e: CancellationException) {
                    throw e
                } catch (e: AppException) {
                    updateLoadMoreError(e.error)
                } catch (_: Exception) {
                    updateLoadMoreError(AppError.MAIL_LOAD_FAILED)
                }
            }
    }

    private fun updateLoadMoreError(error: AppError) {
        _uiState.update { state ->
            if (state.isLoading) {
                state
            } else {
                state.copy(
                    isLoadingMore = false,
                    loadMoreError = error,
                )
            }
        }
    }

    private fun hasMore(
        response: MailRegistryResponse,
        loadedCount: Int,
    ): Boolean {
        if (response.rows.isEmpty()) {
            return false
        }

        return if (response.totalItems > 0) {
            loadedCount < response.totalItems
        } else {
            response.rows.size >= pageSize
        }
    }

    private val pageSize: Int
        get() = settingsRepository.mailPageSize.value
}
