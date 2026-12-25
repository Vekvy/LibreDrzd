package com.libred.ui.navigation

import kotlinx.serialization.Serializable

sealed interface Screen {
    @Serializable
    data object SchoolSelection : Screen

    @Serializable
    data object Login : Screen

    @Serializable
    data object Home : Screen

    @Serializable
    data object Diary : Screen
}
