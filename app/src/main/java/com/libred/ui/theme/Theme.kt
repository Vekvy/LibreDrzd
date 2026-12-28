package com.libred.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import com.libred.data.settings.MaterialStyle
import com.libred.data.settings.PaletteStyle
import com.materialkolor.PaletteStyle as MaterialKolorPaletteStyle
import com.materialkolor.dynamicColorScheme
import com.materialkolor.dynamiccolor.ColorSpec
import com.materialkolor.hct.Hct
import com.materialkolor.ktx.toColor

@Composable
fun LibreDrzdTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    hue: Float = 275f,
    paletteStyle: PaletteStyle = PaletteStyle.TONAL_SPOT,
    materialStyle: MaterialStyle = MaterialStyle.YEAR_2021,
    content: @Composable () -> Unit,
) {
    val context = LocalContext.current
    val clampedHue = hue.coerceIn(0f, 360f)

    val colorScheme: ColorScheme =
        if (dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            remember(darkTheme) {
                if (darkTheme) {
                    dynamicDarkColorScheme(context)
                } else {
                    dynamicLightColorScheme(context)
                }
            }
        } else {
            remember(darkTheme, clampedHue, paletteStyle, materialStyle) {
                val seedColor = Hct.from(clampedHue.toDouble(), 48.0, 50.0).toColor()

                dynamicColorScheme(
                    seedColor = seedColor,
                    isDark = darkTheme,
                    style = paletteStyle.toMaterialKolorPaletteStyle(),
                    specVersion = materialStyle.toSpecVersion(),
                )
            }
        }

    MaterialExpressiveTheme(
        colorScheme = colorScheme,
        motionScheme = MotionScheme.expressive(),
        typography = Typography,
        content = content,
    )
}

private fun PaletteStyle.toMaterialKolorPaletteStyle(): MaterialKolorPaletteStyle =
    when (this) {
        PaletteStyle.TONAL_SPOT -> MaterialKolorPaletteStyle.TonalSpot
        PaletteStyle.VIBRANT -> MaterialKolorPaletteStyle.Vibrant
        PaletteStyle.EXPRESSIVE -> MaterialKolorPaletteStyle.Expressive
        PaletteStyle.FIDELITY -> MaterialKolorPaletteStyle.Fidelity
        PaletteStyle.CONTENT -> MaterialKolorPaletteStyle.Content
        PaletteStyle.NEUTRAL -> MaterialKolorPaletteStyle.Neutral
        PaletteStyle.MONOCHROME -> MaterialKolorPaletteStyle.Monochrome
        PaletteStyle.RAINBOW -> MaterialKolorPaletteStyle.Rainbow
        PaletteStyle.FRUIT_SALAD -> MaterialKolorPaletteStyle.FruitSalad
    }

private fun MaterialStyle.toSpecVersion(): ColorSpec.SpecVersion =
    when (this) {
        MaterialStyle.YEAR_2021 -> ColorSpec.SpecVersion.SPEC_2021
        MaterialStyle.YEAR_2025 -> ColorSpec.SpecVersion.SPEC_2025
    }
