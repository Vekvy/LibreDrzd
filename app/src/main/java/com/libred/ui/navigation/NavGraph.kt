package com.libred.ui.navigation

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.libred.data.AppContainer
import com.libred.data.settings.MaterialStyle
import com.libred.data.settings.PaletteStyle
import com.libred.data.settings.ThemeMode
import com.libred.ui.AppViewModel
import com.libred.ui.animation.predictiveback.AospNavTransition
import com.libred.ui.screens.diary.DiaryScreen
import com.libred.ui.screens.diary.DiaryViewModel
import com.libred.ui.screens.diary.DiaryViewModelFactory
import com.libred.ui.screens.home.HomeScreen
import com.libred.ui.screens.login.LoginScreen
import com.libred.ui.screens.login.LoginViewModel
import com.libred.ui.screens.login.LoginViewModelFactory
import com.libred.ui.screens.login.SchoolSelectionScreen
import com.libred.ui.screens.mail.MailScreen
import com.libred.ui.screens.mail.MailViewModel
import com.libred.ui.screens.mail.MailViewModelFactory
import com.libred.ui.screens.settings.SettingsScreen
import com.libred.ui.screens.settings.SettingsSection
import com.libred.ui.screens.settings.isWideSettingsLayout
import top.yukonga.miuix.kmp.nav.core.NavCornerClipMode
import top.yukonga.miuix.kmp.nav.core.NavDisplay
import top.yukonga.miuix.kmp.nav.core.NavDisplayEffects
import top.yukonga.miuix.kmp.nav.core.rememberNavBackStack
import top.yukonga.miuix.kmp.nav.core.rememberNavSystemCornerRadius

@Composable
fun AppNavGraph(
    themeMode: ThemeMode,
    dynamicColor: Boolean,
    hue: Float,
    paletteStyle: PaletteStyle,
    materialStyle: MaterialStyle,
) {
    val appViewModel: AppViewModel = viewModel()
    val container = appViewModel.container

    val startDestination =
        remember(container) {
            if (container.authRepository.hasStoredAuth()) {
                Screen.Home
            } else {
                Screen.SchoolSelection
            }
        }
    val backStack = rememberNavBackStack<Screen>(startDestination)
    val navigator = remember(backStack) { Navigator(backStack) }

    val loginFactory =
        remember {
            LoginViewModelFactory(container.authRepository)
        }

    val diaryFactory =
        remember {
            DiaryViewModelFactory(container.diaryRepository, container.attachmentStore)
        }

    val mailFactory =
        remember {
            MailViewModelFactory(container.mailRepository, container.settingsRepository)
        }

    val loginViewModel: LoginViewModel = viewModel(factory = loginFactory)
    val loginState by loginViewModel.uiState.collectAsStateWithLifecycle()

    val currentScreen = navigator.current

    LaunchedEffect(loginState.showHome, loginState.isRestoring, currentScreen) {
        if (loginState.isRestoring) {
            return@LaunchedEffect
        }

        if (loginState.showHome) {
            if (currentScreen == Screen.SchoolSelection || currentScreen == Screen.Login) {
                navigator.resetTo(Screen.Home)
            }
            return@LaunchedEffect
        }

        if (currentScreen == Screen.Home) {
            navigator.resetTo(Screen.SchoolSelection)
        }
    }

    LaunchedEffect(container.authRepository) {
        container.authRepository.sessionExpired.collect { expired ->
            if (expired) {
                loginViewModel.onSessionExpired()
                val activeScreen = navigator.current
                val alreadyLoggedOut =
                    activeScreen == Screen.SchoolSelection || activeScreen == Screen.Login
                if (!alreadyLoggedOut) {
                    navigator.resetTo(Screen.SchoolSelection)
                }
                container.authRepository.consumeSessionExpired()
            }
        }
    }

    val systemCornerRadius = rememberNavSystemCornerRadius()
    val backdropColor = MaterialTheme.colorScheme.surfaceContainer
    val effects =
        remember(systemCornerRadius, backdropColor) {
            NavDisplayEffects(
                enableCornerClip = true,
                cornerClipRadius =
                    if (systemCornerRadius <= 0.dp) {
                        32.dp
                    } else {
                        systemCornerRadius
                    },
                cornerClipMode = NavCornerClipMode.All,
                dimAmount = 0.5f,
                backdropColor = backdropColor,
                blockInputDuringTransition = false,
            )
        }

    NavDisplay(
        backStack = backStack,
        onBack = { navigator.pop() },
        transition = AospNavTransition,
        effects = effects,
    ) {
        entry<Screen.SchoolSelection> {
            SchoolSelectionScreen(
                state = loginState,
                onSchoolExpandedChange = loginViewModel::onSchoolExpandedChange,
                onSchoolSelected = loginViewModel::onSchoolSelected,
                onRetrySchool = loginViewModel::loadSchoolForm,
                onContinueClick = {
                    if (loginState.canContinue) {
                        navigator.push(Screen.Login)
                    }
                },
                onSettingsClick = { navigator.push(Screen.Settings) },
            )
        }

        entry<Screen.Login> {
            LoginScreen(
                state = loginState,
                onLoginClick = loginViewModel::login,
                onChangeSchoolClick = { navigator.pop() },
            )
        }

        entry<Screen.Home> {
            HomeScreen(
                restoreError = loginState.restoreError,
                isRestoring = loginState.isRestoring,
                actionsEnabled = loginState.homeActionsEnabled,
                onRetryRestore = loginViewModel::retryRestore,
                onDiaryClick = { navigator.push(Screen.Diary) },
                onMailClick = { navigator.push(Screen.Mail) },
                onSettingsClick = { navigator.push(Screen.Settings) },
            )
        }

        entry<Screen.Settings> {
            SettingsDestination(
                section = null,
                accountAvailable = loginState.showHome,
                navigator = navigator,
                container = container,
                themeMode = themeMode,
                dynamicColor = dynamicColor,
                hue = hue,
                paletteStyle = paletteStyle,
                materialStyle = materialStyle,
            )
        }

        entry<Screen.Account> {
            SettingsDestination(
                section = SettingsSection.ACCOUNT,
                accountAvailable = loginState.showHome,
                navigator = navigator,
                container = container,
                themeMode = themeMode,
                dynamicColor = dynamicColor,
                hue = hue,
                paletteStyle = paletteStyle,
                materialStyle = materialStyle,
            )
        }

        entry<Screen.Appearance> {
            SettingsDestination(
                section = SettingsSection.APPEARANCE,
                accountAvailable = loginState.showHome,
                navigator = navigator,
                container = container,
                themeMode = themeMode,
                dynamicColor = dynamicColor,
                hue = hue,
                paletteStyle = paletteStyle,
                materialStyle = materialStyle,
            )
        }

        entry<Screen.MailSettings> {
            SettingsDestination(
                section = SettingsSection.MAIL,
                accountAvailable = loginState.showHome,
                navigator = navigator,
                container = container,
                themeMode = themeMode,
                dynamicColor = dynamicColor,
                hue = hue,
                paletteStyle = paletteStyle,
                materialStyle = materialStyle,
            )
        }

        entry<Screen.About> {
            SettingsDestination(
                section = SettingsSection.ABOUT,
                accountAvailable = loginState.showHome,
                navigator = navigator,
                container = container,
                themeMode = themeMode,
                dynamicColor = dynamicColor,
                hue = hue,
                paletteStyle = paletteStyle,
                materialStyle = materialStyle,
            )
        }

        entry<Screen.Diary> {
            val diaryViewModel: DiaryViewModel = viewModel(factory = diaryFactory)
            val state by diaryViewModel.uiState.collectAsStateWithLifecycle()

            DiaryScreen(
                state = state,
                onBackClick = { navigator.pop() },
                onRetry = diaryViewModel::refresh,
                onPreviousWeekClick = diaryViewModel::previousWeek,
                onCurrentWeekClick = diaryViewModel::goToCurrentWeek,
                onNextWeekClick = diaryViewModel::nextWeek,
                onAssignmentClick = { assignment, subject ->
                    diaryViewModel.openAssignment(assignment, subject)
                },
                onPastAssignmentClick = { assignment ->
                    diaryViewModel.openAssignment(assignment)
                },
                onAssignmentDismiss = diaryViewModel::dismissAssignment,
                onAssignmentRetry = diaryViewModel::retryAssignment,
                onAttachmentClick = diaryViewModel::openAttachments,
                onAttachmentDismiss = diaryViewModel::dismissAttachments,
                onAttachmentDownload = diaryViewModel::downloadAttachment,
                onAttachmentPreview = diaryViewModel::previewAttachment,
                onAttachmentPreviewDismiss = diaryViewModel::dismissAttachmentPreview,
                onAttachmentPermissionDenied = diaryViewModel::reportAttachmentPermissionDenied,
                onAttachmentNoticeConsumed = diaryViewModel::consumeAttachmentNotice,
            )
        }

        entry<Screen.Mail> {
            val mailViewModel: MailViewModel = viewModel(factory = mailFactory)
            val state by mailViewModel.uiState.collectAsStateWithLifecycle()

            MailScreen(
                state = state,
                onBackClick = { navigator.pop() },
                onRetry = mailViewModel::refresh,
                onLoadMore = mailViewModel::loadNextPage,
                onRetryLoadMore = mailViewModel::retryLoadMore,
            )
        }
    }
}

@Composable
private fun SettingsDestination(
    section: SettingsSection?,
    accountAvailable: Boolean,
    navigator: Navigator,
    container: AppContainer,
    themeMode: ThemeMode,
    dynamicColor: Boolean,
    hue: Float,
    paletteStyle: PaletteStyle,
    materialStyle: MaterialStyle,
) {
    val settingsRepository = container.settingsRepository
    val isWide = isWideSettingsLayout()
    val mailPageSize by settingsRepository.mailPageSize.collectAsStateWithLifecycle()

    SettingsScreen(
        section = section,
        accountAvailable = accountAvailable,
        displayName = container.authRepository.studentName.orEmpty(),
        username = container.authRepository.savedUsername.orEmpty(),
        onSignOutClick = container.authRepository::expireSession,
        themeMode = themeMode,
        dynamicColor = dynamicColor,
        hue = hue,
        paletteStyle = paletteStyle,
        materialStyle = materialStyle,
        mailPageSize = mailPageSize,
        onThemeModeChange = settingsRepository::setThemeMode,
        onDynamicColorChange = settingsRepository::setDynamicColor,
        onHueChange = settingsRepository::setHue,
        onHueChangeFinished = settingsRepository::commitHue,
        onPaletteStyleChange = settingsRepository::setPaletteStyle,
        onMaterialStyleChange = settingsRepository::setMaterialStyle,
        onMailPageSizeChange = settingsRepository::setMailPageSize,
        onSectionClick = { target -> navigator.push(target.toScreen()) },
        onSectionReplace = { target -> navigator.replace(target.toScreen()) },
        onBackClick = {
            if (isWide) {
                if (!navigator.popTo(Screen.Home)) {
                    navigator.pop()
                }
            } else {
                navigator.pop()
            }
        },
    )
}

private fun SettingsSection.toScreen(): Screen =
    when (this) {
        SettingsSection.ACCOUNT -> Screen.Account
        SettingsSection.APPEARANCE -> Screen.Appearance
        SettingsSection.MAIL -> Screen.MailSettings
        SettingsSection.ABOUT -> Screen.About
    }
