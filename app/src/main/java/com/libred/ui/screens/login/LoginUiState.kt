package com.libred.ui.screens.login

import androidx.compose.foundation.text.input.TextFieldState

data class LoginUiState(
    val username: TextFieldState = TextFieldState(),
    val password: TextFieldState = TextFieldState(),
    val isLoading: Boolean = false,
    val isLoggedIn: Boolean = false,
    val errorMessage: String? = null,
) {
    val canLogin: Boolean
        get() =
            username.text.isNotBlank() &&
                password.text.isNotBlank() &&
                !isLoading
}
