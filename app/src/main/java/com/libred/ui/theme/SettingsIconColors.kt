package com.libred.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance

enum class SettingsIconTone(
    private val darkContainerColor: Color,
    private val lightContainerColor: Color,
    val contentColor: Color,
) {
    BLUE(
        darkContainerColor = Color(0xFF67D4FF),
        lightContainerColor = Color(0xFFBDE9FF),
        contentColor = Color(0xFF004D68),
    ),
    LIGHT_BLUE(
        darkContainerColor = Color(0xFFA1C9FF),
        lightContainerColor = Color(0xFFD0E4FF),
        contentColor = Color(0xFF04409F),
    ),
    PINK(
        darkContainerColor = Color(0xFFFFAEE4),
        lightContainerColor = Color(0xFFFFD8EF),
        contentColor = Color(0xFF8D0053),
    ),
    PEACH(
        darkContainerColor = Color(0xFFFFB683),
        lightContainerColor = Color(0xFFFFDCC3),
        contentColor = Color(0xFF753403),
    ),
    YELLOW(
        darkContainerColor = Color(0xFFFCBD00),
        lightContainerColor = Color(0xFFFFE07C),
        contentColor = Color(0xFF6D3A01),
    ),
    GREEN(
        darkContainerColor = Color(0xFF80DA88),
        lightContainerColor = Color(0xFFBEEFBB),
        contentColor = Color(0xFF00522C),
    ),
    GRAY(
        darkContainerColor = Color(0xFFC7C7C7),
        lightContainerColor = Color(0xFFE3E3E3),
        contentColor = Color(0xFF474747),
    ),
    CYAN(
        darkContainerColor = Color(0xFF60D5F3),
        lightContainerColor = Color(0xFFACEDFF),
        contentColor = Color(0xFF004E5D),
    ),
    RED(
        darkContainerColor = Color(0xFFFFB3AE),
        lightContainerColor = Color(0xFFFFDADC),
        contentColor = Color(0xFF8A1A16),
    ),
    PURPLE(
        darkContainerColor = Color(0xFFD9BAFD),
        lightContainerColor = Color(0xFFEEDCFE),
        contentColor = Color(0xFF5629A4),
    ),
    ;

    @Composable
    fun containerColor(): Color =
        if (MaterialTheme.colorScheme.surface.luminance() < 0.5f) {
            darkContainerColor
        } else {
            lightContainerColor
        }
}
