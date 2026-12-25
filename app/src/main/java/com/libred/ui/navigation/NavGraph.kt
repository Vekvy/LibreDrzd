package com.libred.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.libred.ui.AppViewModel
import com.libred.ui.screens.diary.DiaryScreen
import com.libred.ui.screens.diary.DiaryViewModel
import com.libred.ui.screens.diary.DiaryViewModelFactory
import com.libred.ui.screens.home.HomeScreen
import com.libred.ui.screens.login.LoginScreen
import com.libred.ui.screens.login.LoginViewModel
import com.libred.ui.screens.login.LoginViewModelFactory
import com.libred.ui.screens.login.SchoolSelectionScreen
import kotlinx.coroutines.flow.collect

@Composable
fun AppNavGraph() {
    val navController = rememberNavController()

    val appViewModel: AppViewModel = viewModel()
    val container = appViewModel.container

    val loginFactory =
        remember {
            LoginViewModelFactory(container.authRepository)
        }

    val diaryFactory =
        remember {
            DiaryViewModelFactory(container.diaryRepository)
        }

    val loginViewModel: LoginViewModel = viewModel(factory = loginFactory)
    val loginState by loginViewModel.uiState.collectAsStateWithLifecycle()

    var wasLoggedIn by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(loginState.isLoggedIn) {
        if (loginState.isLoggedIn && !wasLoggedIn) {
            wasLoggedIn = true
            navController.navigate(Screen.Home) {
                popUpTo(Screen.SchoolSelection) {
                    inclusive = true
                }
                launchSingleTop = true
            }
        } else {
            wasLoggedIn = loginState.isLoggedIn
        }
    }

    LaunchedEffect(container.authRepository) {
        container.authRepository.sessionExpired.collect { expired ->
            if (expired) {
                loginViewModel.onSessionExpired()
                navController.navigate(Screen.SchoolSelection) {
                    popUpTo(Screen.Home) {
                        inclusive = true
                    }
                    launchSingleTop = true
                }
                container.authRepository.consumeSessionExpired()
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = Screen.SchoolSelection,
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
                onDiaryClick = {
                    navController.navigate(Screen.Diary)
                },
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
            )
        }
    }
}
