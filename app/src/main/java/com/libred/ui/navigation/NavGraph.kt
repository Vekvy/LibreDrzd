package com.libred.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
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

    LaunchedEffect(container.authRepository) {
        container.authRepository.sessionExpired.collect { expired ->
            if (expired) {
                navController.navigate(Screen.Login) {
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
        startDestination = Screen.Login,
    ) {
        composable<Screen.Login> { backStackEntry ->
            val loginViewModel: LoginViewModel =
                viewModel(
                    viewModelStoreOwner = backStackEntry,
                    factory = loginFactory,
                )

            val state by loginViewModel.uiState.collectAsStateWithLifecycle()

            LaunchedEffect(state.isLoggedIn) {
                if (state.isLoggedIn) {
                    navController.navigate(Screen.Home) {
                        popUpTo(Screen.Login) {
                            inclusive = true
                        }
                    }
                }
            }

            LoginScreen(
                state = state,
                onLoginClick = loginViewModel::login,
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
