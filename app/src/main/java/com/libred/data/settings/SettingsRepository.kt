package com.libred.data.settings

import android.content.Context
import androidx.core.content.edit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow

class SettingsRepository(
    context: Context,
) {
    private val prefs =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _themeMode = MutableStateFlow(readThemeMode())
    val themeMode = _themeMode.asStateFlow()

    private val _dynamicColor = MutableStateFlow(prefs.getBoolean(DYNAMIC_COLOR_KEY, true))
    val dynamicColor = _dynamicColor.asStateFlow()

    private val _hue = MutableStateFlow(readHue())
    val hue = _hue.asStateFlow()

    private val _paletteStyle = MutableStateFlow(readPaletteStyle())
    val paletteStyle = _paletteStyle.asStateFlow()

    private val _materialStyle = MutableStateFlow(readMaterialStyle())
    val materialStyle = _materialStyle.asStateFlow()

    private val _mailPageSize = MutableStateFlow(readMailPageSize())
    val mailPageSize = _mailPageSize.asStateFlow()

    fun setThemeMode(mode: ThemeMode) {
        prefs.edit { putString(THEME_MODE_KEY, mode.name) }
        _themeMode.value = mode
    }

    fun setDynamicColor(enabled: Boolean) {
        prefs.edit { putBoolean(DYNAMIC_COLOR_KEY, enabled) }
        _dynamicColor.value = enabled
    }

    fun setHue(hue: Float) {
        _hue.value = hue.coerceIn(MIN_HUE, MAX_HUE)
    }

    fun commitHue() {
        prefs.edit { putFloat(HUE_KEY, _hue.value) }
    }

    fun setPaletteStyle(style: PaletteStyle) {
        prefs.edit { putString(PALETTE_STYLE_KEY, style.name) }
        _paletteStyle.value = style
    }

    fun setMaterialStyle(style: MaterialStyle) {
        prefs.edit { putString(MATERIAL_STYLE_KEY, style.name) }
        _materialStyle.value = style
    }

    fun setMailPageSize(count: Int) {
        val normalized = MailPageSize.normalize(count)
        prefs.edit { putInt(MAIL_PAGE_SIZE_KEY, normalized) }
        _mailPageSize.value = normalized
    }

    private fun readThemeMode(): ThemeMode =
        runCatching {
            ThemeMode.valueOf(prefs.getString(THEME_MODE_KEY, ThemeMode.SYSTEM.name).orEmpty())
        }.getOrDefault(ThemeMode.SYSTEM)

    private fun readHue(): Float =
        prefs.getFloat(HUE_KEY, DEFAULT_HUE).coerceIn(MIN_HUE, MAX_HUE)

    private fun readPaletteStyle(): PaletteStyle =
        runCatching {
            PaletteStyle.valueOf(
                prefs.getString(PALETTE_STYLE_KEY, PaletteStyle.TONAL_SPOT.name).orEmpty(),
            )
        }.getOrDefault(PaletteStyle.TONAL_SPOT)

    private fun readMaterialStyle(): MaterialStyle =
        runCatching {
            MaterialStyle.valueOf(
                prefs.getString(MATERIAL_STYLE_KEY, MaterialStyle.YEAR_2021.name).orEmpty(),
            )
        }.getOrDefault(MaterialStyle.YEAR_2021)

    private fun readMailPageSize(): Int =
        MailPageSize.normalize(
            prefs.getInt(MAIL_PAGE_SIZE_KEY, MailPageSize.DEFAULT),
        )

    private companion object {
        const val PREFS_NAME = "libredrzd_settings"
        const val THEME_MODE_KEY = "theme_mode"
        const val DYNAMIC_COLOR_KEY = "dynamic_color"
        const val HUE_KEY = "hue"
        const val PALETTE_STYLE_KEY = "palette_style"
        const val MATERIAL_STYLE_KEY = "material_style"
        const val MAIL_PAGE_SIZE_KEY = "mail_page_size"
        const val DEFAULT_HUE = 275f
        const val MIN_HUE = 0f
        const val MAX_HUE = 360f
    }
}
