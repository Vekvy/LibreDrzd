package com.libred.ui.screens.settings

import android.os.Build
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.libred.R
import com.libred.data.settings.MaterialStyle
import com.libred.data.settings.PaletteStyle
import com.libred.data.settings.ThemeMode
import com.libred.ui.components.SettingsCardType
import com.libred.ui.components.SettingsDropdownCard
import com.libred.ui.components.SettingsGroup
import com.libred.ui.components.SettingsRadioCard
import com.libred.ui.components.SettingsSectionHeader
import com.libred.ui.components.SettingsSliderCard
import com.libred.ui.components.SettingsSliderStyle
import com.libred.ui.components.SettingsSwitchCard
import com.libred.ui.components.settingsCardType
import kotlinx.coroutines.delay
import kotlin.math.roundToInt
import kotlin.time.Duration.Companion.milliseconds

@Composable
internal fun AppearanceSettingsContent(
    themeMode: ThemeMode,
    dynamicColor: Boolean,
    hue: Float,
    paletteStyle: PaletteStyle,
    materialStyle: MaterialStyle,
    onThemeModeChange: (ThemeMode) -> Unit,
    onDynamicColorChange: (Boolean) -> Unit,
    onHueChange: (Float) -> Unit,
    onHueChangeFinished: () -> Unit,
    onPaletteStyleChange: (PaletteStyle) -> Unit,
    onMaterialStyleChange: (MaterialStyle) -> Unit,
) {
    val wallpaperColorsAvailable = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S
    val useWallpaperColors = wallpaperColorsAvailable && dynamicColor
    val paletteVisible = !useWallpaperColors

    val colorItemCount = (if (wallpaperColorsAvailable) 1 else 0) + 3

    var previewHue by remember { mutableFloatStateOf(hue) }

    LaunchedEffect(hue) {
        if (previewHue != hue) {
            previewHue = hue
        }
    }

    LaunchedEffect(previewHue) {
        if (previewHue != hue) {
            delay(HUE_PREVIEW_DEBOUNCE_MS.milliseconds)
            onHueChange(previewHue)
        }
    }

    SettingsSectionHeader(title = R.string.settings_theme)

    SettingsGroup {
        ThemeMode.entries.forEachIndexed { index, mode ->
            SettingsRadioCard(
                title = stringResource(themeModeTitle(mode)),
                description = stringResource(themeModeDescription(mode)),
                selected = themeMode == mode,
                onClick = { onThemeModeChange(mode) },
                type = settingsCardType(index, ThemeMode.entries.size),
            )
        }
    }

    Spacer(modifier = Modifier.height(8.dp))

    SettingsSectionHeader(title = R.string.settings_color)

    SettingsGroup {
        if (wallpaperColorsAvailable) {
            SettingsSwitchCard(
                title = stringResource(R.string.dynamic_colors),
                description = stringResource(R.string.dynamic_colors_description),
                checked = dynamicColor,
                onCheckedChange = onDynamicColorChange,
                type =
                    if (paletteVisible) {
                        SettingsCardType.FIRST
                    } else {
                        SettingsCardType.SINGLE
                    },
            )
        }

        AnimatedVisibility(
            visible = paletteVisible,
            enter = fadeIn(tween(200)) + expandVertically(tween(250)),
            exit = fadeOut(tween(150)) + shrinkVertically(tween(200)),
        ) {
            val firstIndex = if (wallpaperColorsAvailable) 1 else 0

            SettingsGroup {
                SettingsSliderCard(
                    title = stringResource(R.string.settings_hue),
                    description = stringResource(R.string.settings_hue_description),
                    value = previewHue,
                    valueText = "${previewHue.roundToInt()}°",
                    onValueChange = { value -> previewHue = value },
                    onValueChangeFinished = {
                        onHueChange(previewHue)
                        onHueChangeFinished()
                    },
                    valueRange = 0f..360f,
                    style = SettingsSliderStyle.HUE,
                    type = settingsCardType(firstIndex, colorItemCount),
                )

                SettingsDropdownCard(
                    title = stringResource(R.string.settings_palette_style),
                    description = stringResource(R.string.settings_palette_style_description),
                    selected = paletteStyle,
                    options =
                        PaletteStyle.entries.map {
                            it to paletteStyleLabel(it)
                        },
                    onSelect = onPaletteStyleChange,
                    type = settingsCardType(firstIndex + 1, colorItemCount),
                )

                SettingsDropdownCard(
                    title = stringResource(R.string.settings_material_style),
                    description = stringResource(R.string.settings_material_style_description),
                    selected = materialStyle,
                    options =
                        MaterialStyle.entries.map {
                            it to materialStyleLabel(it)
                        },
                    onSelect = onMaterialStyleChange,
                    type = settingsCardType(firstIndex + 2, colorItemCount),
                )
            }
        }
    }
}

private fun themeModeTitle(mode: ThemeMode): Int =
    when (mode) {
        ThemeMode.SYSTEM -> R.string.theme_system
        ThemeMode.LIGHT -> R.string.theme_light
        ThemeMode.DARK -> R.string.theme_dark
    }

private fun themeModeDescription(mode: ThemeMode): Int =
    when (mode) {
        ThemeMode.SYSTEM -> R.string.theme_system_description
        ThemeMode.LIGHT -> R.string.theme_light_description
        ThemeMode.DARK -> R.string.theme_dark_description
    }

@Composable
private fun paletteStyleLabel(style: PaletteStyle): String =
    stringResource(
        when (style) {
            PaletteStyle.TONAL_SPOT -> R.string.palette_style_tonal_spot
            PaletteStyle.VIBRANT -> R.string.palette_style_vibrant
            PaletteStyle.EXPRESSIVE -> R.string.palette_style_expressive
            PaletteStyle.FIDELITY -> R.string.palette_style_fidelity
            PaletteStyle.CONTENT -> R.string.palette_style_content
            PaletteStyle.NEUTRAL -> R.string.palette_style_neutral
            PaletteStyle.MONOCHROME -> R.string.palette_style_monochrome
            PaletteStyle.RAINBOW -> R.string.palette_style_rainbow
            PaletteStyle.FRUIT_SALAD -> R.string.palette_style_fruit_salad
        },
    )

@Composable
private fun materialStyleLabel(style: MaterialStyle): String =
    stringResource(
        when (style) {
            MaterialStyle.YEAR_2021 -> R.string.material_style_2021
            MaterialStyle.YEAR_2025 -> R.string.material_style_2025
        },
    )

private const val HUE_PREVIEW_DEBOUNCE_MS = 80L
