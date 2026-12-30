package com.libred.ui.screens.login

import androidx.compose.foundation.text.input.TextFieldState
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.libred.data.error.AppError
import com.libred.data.error.AppException
import com.libred.data.model.school.SchoolLevel
import com.libred.data.repository.AuthRepository
import com.libred.data.repository.SessionRestoreResult
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.coroutines.coroutineContext

class LoginViewModel(
    private val authRepository: AuthRepository,
) : ViewModel() {
    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState = _uiState.asStateFlow()

    private var schoolJob: Job? = null
    private var cascadeJob: Job? = null

    init {
        restoreOrLoadSchools()
    }

    private fun restoreOrLoadSchools() {
        _uiState.update {
            it.copy(
                isRestoring = true,
                error = null,
                schoolError = null,
            )
        }

        viewModelScope.launch {
            val result =
                try {
                    authRepository.restoreSession()
                } catch (e: CancellationException) {
                    throw e
                } catch (e: AppException) {
                    SessionRestoreResult.Unavailable(e.error)
                } catch (e: Exception) {
                    SessionRestoreResult.Unavailable(AppError.UNKNOWN)
                }

            when (result) {
                SessionRestoreResult.Restored -> {
                    val savedUsername = authRepository.savedUsername
                    _uiState.update { state ->
                        state.copy(
                            isRestoring = false,
                            isLoggedIn = true,
                            restoreError = null,
                            username =
                                if (!savedUsername.isNullOrBlank() && state.username.text.isBlank()) {
                                    TextFieldState(savedUsername)
                                } else {
                                    state.username
                                },
                        )
                    }
                }

                is SessionRestoreResult.Unavailable -> {
                    val savedUsername = authRepository.savedUsername
                    _uiState.update { state ->
                        state.copy(
                            isRestoring = false,
                            isLoggedIn = false,
                            restoreError = result.error,
                            username =
                                if (!savedUsername.isNullOrBlank() && state.username.text.isBlank()) {
                                    TextFieldState(savedUsername)
                                } else {
                                    state.username
                                },
                        )
                    }
                }

                SessionRestoreResult.NoSession -> {
                    val savedUsername = authRepository.savedUsername
                    _uiState.update { state ->
                        state.copy(
                            isRestoring = false,
                            isLoggedIn = false,
                            restoreError = null,
                            username =
                                if (!savedUsername.isNullOrBlank() && state.username.text.isBlank()) {
                                    TextFieldState(savedUsername)
                                } else {
                                    state.username
                                },
                        )
                    }

                    loadSchoolForm()
                }
            }
        }
    }

    fun retryRestore() {
        if (_uiState.value.isRestoring) return

        schoolJob?.cancel()
        cascadeJob?.cancel()
        restoreOrLoadSchools()
    }

    fun loadSchoolForm() {
        schoolJob?.cancel()
        cascadeJob?.cancel()
        schoolJob =
            viewModelScope.launch {
                _uiState.update {
                    it.copy(
                        isSchoolLoading = true,
                        isSchoolBusy = false,
                        schoolError = null,
                        expandedLevel = null,
                        schoolFormCacheVer = null,
                        schoolOptions = emptyMap(),
                        schoolSelected = SchoolLevel.entries.associateWith { null },
                    )
                }

                try {
                    val form = authRepository.loadSchoolForm()

                    coroutineContext.ensureActive()

                    _uiState.update {
                        it.copy(
                            isSchoolLoading = false,
                            isSchoolBusy = false,
                            schoolError = null,
                            schoolFormCacheVer = form.cacheVer,
                            schoolOptions = form.options,
                            schoolSelected = form.selected,
                        )
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: AppException) {
                    _uiState.update {
                        it.copy(
                            isSchoolLoading = false,
                            schoolError = e.error,
                        )
                    }
                } catch (e: Exception) {
                    _uiState.update {
                        it.copy(
                            isSchoolLoading = false,
                            schoolError = AppError.SCHOOL_LOAD_FAILED,
                        )
                    }
                }
            }
    }

    fun onSchoolExpandedChange(
        level: SchoolLevel,
        expanded: Boolean,
    ) {
        val state = _uiState.value

        if (expanded && !isLevelEnabled(state, level)) {
            return
        }

        _uiState.update {
            it.copy(expandedLevel = if (expanded) level else null)
        }
    }

    fun onSchoolSelected(
        level: SchoolLevel,
        optionId: Int,
    ) {
        val state = _uiState.value
        val cacheVer = state.schoolFormCacheVer ?: return

        if (state.isLoading || state.isSchoolLoading || state.isSchoolBusy) {
            return
        }

        if (state.schoolSelected[level] == optionId) {
            _uiState.update { it.copy(expandedLevel = null) }
            return
        }

        val selected = state.schoolSelected.toMutableMap()
        selected[level] = optionId

        val options = state.schoolOptions.toMutableMap()
        SchoolLevel.entries.drop(level.ordinal + 1).forEach { next ->
            selected[next] = null
            options[next] = emptyList()
        }

        val selectedForState = selected.toMap()
        val selectedForCascade = selected.toMutableMap()

        _uiState.update {
            it.copy(
                schoolOptions = options,
                schoolSelected = selectedForState,
                expandedLevel = null,
                isSchoolBusy = false,
                schoolError = null,
                error = null,
            )
        }

        cascadeJob?.cancel()

        if (level != SchoolLevel.SCHOOL) {
            cascadeJob =
                viewModelScope.launch {
                    cascadeFrom(
                        start = level,
                        cacheVer = cacheVer,
                        selected = selectedForCascade,
                    )
                }
        }
    }

    private suspend fun cascadeFrom(
        start: SchoolLevel,
        cacheVer: String,
        selected: MutableMap<SchoolLevel, Int?>,
    ) {
        _uiState.update {
            it.copy(
                isSchoolBusy = true,
                schoolError = null,
            )
        }

        var field: SchoolLevel? = start

        try {
            while (field != null) {
                val next = field.next() ?: break

                val items =
                    authRepository.loadSchoolOptions(
                        cacheVer = cacheVer,
                        level = field,
                        selected = selected.toMap(),
                    )

                currentCoroutineContext().ensureActive()

                val single = items.singleOrNull()
                selected[next] = single?.id

                _uiState.update { state ->
                    state.copy(
                        schoolOptions = state.schoolOptions + (next to items),
                        schoolSelected = selected.toMap(),
                    )
                }

                field = if (single != null) next else null
            }

            currentCoroutineContext().ensureActive()

            _uiState.update {
                it.copy(
                    isSchoolBusy = false,
                    schoolError = null,
                )
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: AppException) {
            _uiState.update {
                it.copy(
                    isSchoolBusy = false,
                    schoolError = e.error,
                )
            }
        } catch (e: Exception) {
            _uiState.update {
                it.copy(
                    isSchoolBusy = false,
                    schoolError = AppError.SCHOOL_OPTIONS_LOAD_FAILED,
                )
            }
        }
    }

    fun onSessionExpired() {
        val savedUsername = authRepository.savedUsername
        _uiState.update {
            it.copy(
                isLoggedIn = false,
                restoreError = null,
                isLoading = false,
                expandedLevel = null,
                username =
                    if (!savedUsername.isNullOrBlank() && it.username.text.isBlank()) {
                        TextFieldState(savedUsername)
                    } else {
                        it.username
                    },
                password = TextFieldState(),
                error = null,
            )
        }
        loadSchoolForm()
    }

    fun login() {
        val state = _uiState.value
        val school = state.selectedSchool

        if (!state.canLogin || school == null) {
            if (school == null && state.username.text.isNotBlank() && state.password.text.isNotBlank()) {
                _uiState.update {
                    it.copy(error = AppError.SCHOOL_SELECTION_REQUIRED)
                }
            }
            return
        }

        val username =
            state.username.text
                .toString()
                .trim()
        val password = state.password.text.toString()

        _uiState.update {
            it.copy(
                isLoading = true,
                error = null,
            )
        }

        viewModelScope.launch {
            try {
                authRepository.login(
                    username = username,
                    password = password,
                    school = school,
                )

                _uiState.update {
                    it.copy(
                        isLoggedIn = true,
                        restoreError = null,
                        password = TextFieldState(),
                    )
                }
            } catch (e: CancellationException) {
                throw e
            } catch (e: AppException) {
                _uiState.update {
                    it.copy(error = e.error)
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(error = AppError.UNKNOWN)
                }
            } finally {
                _uiState.update {
                    it.copy(isLoading = false)
                }
            }
        }
    }

    private fun isLevelEnabled(
        state: LoginUiState,
        level: SchoolLevel,
    ): Boolean {
        if (state.isLoading || state.isSchoolLoading || state.isSchoolBusy || state.schoolError != null) {
            return false
        }

        val previous = SchoolLevel.entries.getOrNull(level.ordinal - 1)
        val parentSelected = previous == null || state.schoolSelected[previous] != null

        return parentSelected && state.schoolOptions[level].orEmpty().isNotEmpty()
    }
}
