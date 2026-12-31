package com.libred.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.libred.data.AppContainer
import com.libred.data.settings.MaterialStyle
import com.libred.data.settings.PaletteStyle
import com.libred.data.settings.ThemeMode
import com.libred.ui.AppViewModel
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

@Composable
fun AppNavGraph(
    themeMode: ThemeMode,
    dynamicColor: Boolean,
    hue: Float,
    paletteStyle: PaletteStyle,
    materialStyle: MaterialStyle,
) {
    val navController = rememberNavController()

    val appViewModel: AppViewModel = viewModel()
    val container = appViewModel.container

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

    val currentBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = currentBackStackEntry?.destination

    LaunchedEffect(loginState.showHome, loginState.isRestoring, currentDestination) {
        if (loginState.isRestoring) {
            return@LaunchedEffect
        }

        if (loginState.showHome) {
            if (currentDestination?.hasRoute<Screen.SchoolSelection>() == true ||
                currentDestination?.hasRoute<Screen.Login>() == true
            ) {
                navController.navigate(Screen.Home) {
                    popUpTo(Screen.SchoolSelection) {
                        inclusive = true
                    }
                    launchSingleTop = true
                }
            }
            return@LaunchedEffect
        }

        if (currentDestination?.hasRoute<Screen.Home>() == true) {
            navController.navigate(Screen.SchoolSelection) {
                popUpTo(Screen.Home) {
                    inclusive = true
                }
                launchSingleTop = true
            }
        }
    }

    LaunchedEffect(container.authRepository) {
        container.authRepository.sessionExpired.collect { expired ->
            if (expired) {
                loginViewModel.onSessionExpired()
                val destination = navController.currentDestination
                val alreadyLoggedOut =
                    destination?.hasRoute<Screen.SchoolSelection>() == true ||
                        destination?.hasRoute<Screen.Login>() == true
                if (!alreadyLoggedOut) {
                    navController.navigate(Screen.SchoolSelection) {
                        popUpTo(Screen.Home) {
                            inclusive = true
                        }
                        launchSingleTop = true
                    }
                }
                container.authRepository.consumeSessionExpired()
            }
        }
    }

    val startDestination =
        remember(container) {
            if (container.authRepository.hasStoredAuth()) {
                Screen.Home
            } else {
                Screen.SchoolSelection
            }
        }

    // TODO: expressive animation
    NavHost(
        navController = navController,
        startDestination = startDestination,
    ) {
        composable<Screen.SchoolSelection> {
            SchoolSelectionScreen(
                state = loginState,
                onSchoolExpandedChange = loginViewModel::onSchoolExpandedChange,
                onSchoolSelected = loginViewModel::onSchoolSelected,
                onRetrySchool = loginViewModel::loadSchoolForm,
                onContinueClick = {
                    if (loginState.canContinue) {
                        navController.navigate(Screen.Login)
                    }
                },
                onSettingsClick = {
                    navController.navigate(Screen.Settings) {
                        launchSingleTop = true
                    }
                },
            )
        }

        composable<Screen.Login> {
            LoginScreen(
                state = loginState,
                onLoginClick = loginViewModel::login,
                onChangeSchoolClick = {
                    navController.popBackStack()
                },
            )
        }

        composable<Screen.Home> {
            HomeScreen(
                restoreError = loginState.restoreError,
                isRestoring = loginState.isRestoring,
                actionsEnabled = loginState.homeActionsEnabled,
                onRetryRestore = loginViewModel::retryRestore,
                onDiaryClick = {
                    navController.navigate(Screen.Diary)
                },
                onMailClick = {
                    navController.navigate(Screen.Mail)
                },
                onSettingsClick = {
                    navController.navigate(Screen.Settings)
                },
            )
        }

        composable<Screen.Settings> {
            SettingsDestination(
                section = null,
                accountAvailable = loginState.showHome,
                navController = navController,
                container = container,
                themeMode = themeMode,
                dynamicColor = dynamicColor,
                hue = hue,
                paletteStyle = paletteStyle,
                materialStyle = materialStyle,
            )
        }

        composable<Screen.Account> {
            SettingsDestination(
                section = SettingsSection.ACCOUNT,
                accountAvailable = loginState.showHome,
                navController = navController,
                container = container,
                themeMode = themeMode,
                dynamicColor = dynamicColor,
                hue = hue,
                paletteStyle = paletteStyle,
                materialStyle = materialStyle,
            )
        }

        composable<Screen.Appearance> {
            SettingsDestination(
                section = SettingsSection.APPEARANCE,
                accountAvailable = loginState.showHome,
                navController = navController,
                container = container,
                themeMode = themeMode,
                dynamicColor = dynamicColor,
                hue = hue,
                paletteStyle = paletteStyle,
                materialStyle = materialStyle,
            )
        }

        composable<Screen.MailSettings> {
            SettingsDestination(
                section = SettingsSection.MAIL,
                accountAvailable = loginState.showHome,
                navController = navController,
                container = container,
                themeMode = themeMode,
                dynamicColor = dynamicColor,
                hue = hue,
                paletteStyle = paletteStyle,
                materialStyle = materialStyle,
            )
        }

        composable<Screen.About> {
            SettingsDestination(
                section = SettingsSection.ABOUT,
                accountAvailable = loginState.showHome,
                navController = navController,
                container = container,
                themeMode = themeMode,
                dynamicColor = dynamicColor,
                hue = hue,
                paletteStyle = paletteStyle,
                materialStyle = materialStyle,
            )
        }

        composable<Screen.Diary> { backStackEntry ->
            val diaryViewModel: DiaryViewModel =
                viewModel(
                    viewModelStoreOwner = backStackEntry,
                    factory = diaryFactory,
                )

            val state by diaryViewModel.uiState.collectAsStateWithLifecycle()

            DiaryScreen(
                state = state,
                onBackClick = {
                    navController.popBackStack()
                },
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

        composable<Screen.Mail> { backStackEntry ->
            val mailViewModel: MailViewModel =
                viewModel(
                    viewModelStoreOwner = backStackEntry,
                    factory = mailFactory,
                )

            val state by mailViewModel.uiState.collectAsStateWithLifecycle()

            MailScreen(
                state = state,
                onBackClick = {
                    navController.popBackStack()
                },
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
    navController: NavHostController,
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
        onSectionClick = { target ->
            navController.navigateToSettingsSection(target)
        },
        onSectionReplace = { target ->
            navController.replaceWithSettingsSection(target)
        },
        onBackClick = {
            if (isWide) {
                if (!navController.popBackStack(Screen.Home, inclusive = false)) {
                    navController.popBackStack()
                }
            } else {
                navController.popBackStack()
            }
        },
    )
}

private fun NavHostController.navigateToSettingsSection(section: SettingsSection) {
    when (section) {
        SettingsSection.ACCOUNT -> navigate(Screen.Account)
        SettingsSection.APPEARANCE -> navigate(Screen.Appearance)
        SettingsSection.MAIL -> navigate(Screen.MailSettings)
        SettingsSection.ABOUT -> navigate(Screen.About)
    }
}

private fun NavHostController.replaceWithSettingsSection(section: SettingsSection) {
    when (section) {
        SettingsSection.ACCOUNT -> navigateReplacingCurrent(Screen.Account)
        SettingsSection.APPEARANCE -> navigateReplacingCurrent(Screen.Appearance)
        SettingsSection.MAIL -> navigateReplacingCurrent(Screen.MailSettings)
        SettingsSection.ABOUT -> navigateReplacingCurrent(Screen.About)
    }
}

private inline fun <reified T : Any> NavHostController.navigateReplacingCurrent(route: T) {
    val currentDestinationId = currentDestination?.id

    if (currentDestinationId == null) {
        navigate(route)
    } else {
        navigate(route) {
            popUpTo(currentDestinationId) {
                inclusive = true
            }
            launchSingleTop = true
        }
    }
}
