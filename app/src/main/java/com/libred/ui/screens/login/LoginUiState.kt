package com.libred.ui.screens.login

import androidx.compose.foundation.text.input.TextFieldState
import com.libred.data.error.AppError
import com.libred.data.model.school.SchoolLevel
import com.libred.data.model.school.SchoolOption
import com.libred.data.model.school.SchoolSelection

data class LoginUiState(
    val username: TextFieldState = TextFieldState(),
    val password: TextFieldState = TextFieldState(),
    val schoolOptions: Map<SchoolLevel, List<SchoolOption>> = emptyMap(),
    val schoolSelected: Map<SchoolLevel, Int?> =
        SchoolLevel.entries.associateWith { null },
    val schoolFormCacheVer: String? = null,
    val expandedLevel: SchoolLevel? = null,
    val isSchoolLoading: Boolean = false,
    val isSchoolBusy: Boolean = false,
    val isRestoring: Boolean = true,
    val isLoading: Boolean = false,
    val isLoggedIn: Boolean = false,
    val restoreError: AppError? = null,
    val error: AppError? = null,
    val schoolError: AppError? = null,
) {
    val showHome: Boolean
        get() = isLoggedIn || restoreError != null

    val homeActionsEnabled: Boolean
        get() = isLoggedIn && restoreError == null

    val selectedSchool: SchoolSelection?
        get() = SchoolSelection.from(schoolSelected)

    val canContinue: Boolean
        get() =
            selectedSchool != null &&
                !isRestoring &&
                !isLoading &&
                !isSchoolLoading &&
                !isSchoolBusy &&
                schoolError == null

    val canLogin: Boolean
        get() =
            username.text.isNotBlank() &&
                password.text.isNotBlank() &&
                selectedSchool != null &&
                !isRestoring &&
                !isLoading &&
                !isSchoolLoading &&
                !isSchoolBusy &&
                schoolError == null
}
