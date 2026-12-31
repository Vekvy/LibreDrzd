package com.libred

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.libred.data.settings.ThemeMode
import com.libred.ui.AppViewModel
import com.libred.ui.navigation.AppNavGraph
import com.libred.ui.theme.LibreDrzdTheme

class MainActivity : ComponentActivity() {
    private val appViewModel: AppViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            val themeMode by
                appViewModel.container.settingsRepository.themeMode
                    .collectAsStateWithLifecycle()
            val dynamicColor by
                appViewModel.container.settingsRepository.dynamicColor
                    .collectAsStateWithLifecycle()
            val hue by
                appViewModel.container.settingsRepository.hue
                    .collectAsStateWithLifecycle()
            val paletteStyle by
                appViewModel.container.settingsRepository.paletteStyle
                    .collectAsStateWithLifecycle()
            val materialStyle by
                appViewModel.container.settingsRepository.materialStyle
                    .collectAsStateWithLifecycle()
            val darkTheme =
                when (themeMode) {
                    ThemeMode.SYSTEM -> isSystemInDarkTheme()
                    ThemeMode.LIGHT -> false
                    ThemeMode.DARK -> true
                }

            DisposableEffect(darkTheme) {
                enableEdgeToEdge(
                    statusBarStyle =
                        SystemBarStyle.auto(
                            lightScrim = android.graphics.Color.TRANSPARENT,
                            darkScrim = android.graphics.Color.TRANSPARENT,
                            detectDarkMode = { darkTheme },
                        ),
                    navigationBarStyle =
                        SystemBarStyle.auto(
                            lightScrim = LIGHT_NAVIGATION_SCRIM,
                            darkScrim = DARK_NAVIGATION_SCRIM,
                            detectDarkMode = { darkTheme },
                        ),
                )
                onDispose {}
            }

            LibreDrzdTheme(
                darkTheme = darkTheme,
                dynamicColor = dynamicColor,
                hue = hue,
                paletteStyle = paletteStyle,
                materialStyle = materialStyle,
            ) {
                AppNavGraph(
                    themeMode = themeMode,
                    dynamicColor = dynamicColor,
                    hue = hue,
                    paletteStyle = paletteStyle,
                    materialStyle = materialStyle,
                )
            }
        }
    }

    private companion object {
        val LIGHT_NAVIGATION_SCRIM = android.graphics.Color.argb(0xe6, 0xFF, 0xFF, 0xFF)
        val DARK_NAVIGATION_SCRIM = android.graphics.Color.argb(0x80, 0x1b, 0x1b, 0x1b)
    }
}
