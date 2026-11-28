package com.libred.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.libred.ui.screens.diary.DiaryScreen
import com.libred.ui.screens.home.HomeScreen

@Composable
fun AppNavGraph() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Screen.Home,
    ) {
        composable<Screen.Home> {
            HomeScreen(
                onDiaryClick = {
                    navController.navigate(Screen.Diary)
                },
            )
        }

        composable<Screen.Diary> {
            DiaryScreen()
        }
    }
}
