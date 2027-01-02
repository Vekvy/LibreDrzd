package com.libred.ui.navigation

import kotlinx.serialization.Serializable
import top.yukonga.miuix.kmp.nav.core.NavKey

@Serializable
sealed interface Screen : NavKey {
    @Serializable
    data object SchoolSelection : Screen

    @Serializable
    data object Login : Screen

    @Serializable
    data object Home : Screen

    @Serializable
    data object Diary : Screen

    @Serializable
    data object Mail : Screen

    @Serializable
    data object Settings : Screen

    @Serializable
    data object Account : Screen

    @Serializable
    data object Appearance : Screen

    @Serializable
    data object MailSettings : Screen

    @Serializable
    data object About : Screen
}
