package com.libred.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.libred.data.network.AuthApi
import com.libred.data.network.createSchoolHttpClient
import com.libred.data.repository.AuthRepository
import com.libred.ui.screens.diary.DiaryScreen
import com.libred.ui.screens.home.HomeScreen
import com.libred.ui.screens.login.LoginScreen
import com.libred.ui.screens.login.LoginViewModel
import com.libred.ui.screens.login.LoginViewModelFactory

@Composable
fun AppNavGraph() {
    val navController = rememberNavController()

    val httpClient = remember { createSchoolHttpClient() }
    val authApi = remember { AuthApi(httpClient) }
    val authRepository = remember { AuthRepository(authApi) }
    val loginFactory =
        remember {
            LoginViewModelFactory(authRepository)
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

        composable<Screen.Diary> {
            DiaryScreen(onBackClick = {
                navController.popBackStack()
            })
        }
    }
}
