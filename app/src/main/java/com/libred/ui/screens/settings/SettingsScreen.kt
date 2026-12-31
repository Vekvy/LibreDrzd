package com.libred.ui.screens.settings

import androidx.activity.compose.BackHandler
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.libred.R
import com.libred.data.settings.MaterialStyle
import com.libred.data.settings.PaletteStyle
import com.libred.data.settings.ThemeMode
import com.libred.ui.components.SettingsCardType
import com.libred.ui.components.SettingsGroup
import com.libred.ui.components.SettingsIconCard
import com.libred.ui.components.settingsCardType
import com.libred.ui.theme.SettingsIconTone

internal enum class SettingsSection(
    @StringRes val title: Int,
    @StringRes val description: Int,
    @DrawableRes val icon: Int,
    val iconTone: SettingsIconTone,
) {
    ACCOUNT(
        title = R.string.settings_account,
        description = R.string.settings_account_description,
        icon = R.drawable.account_circle_fill,
        iconTone = SettingsIconTone.PINK,
    ),
    APPEARANCE(
        title = R.string.settings_appearance,
        description = R.string.settings_appearance_description,
        icon = R.drawable.palette_fill,
        iconTone = SettingsIconTone.PEACH,
    ),
    MAIL(
        title = R.string.settings_mail,
        description = R.string.settings_mail_description,
        icon = R.drawable.stacked_email_fill,
        iconTone = SettingsIconTone.YELLOW,
    ),
    ABOUT(
        title = R.string.settings_about,
        description = R.string.settings_about_description,
        icon = R.drawable.book_ribbon_fill,
        iconTone = SettingsIconTone.GRAY,
    ),
}

private val settingsSectionGroups =
    listOf(
        listOf(SettingsSection.ACCOUNT, SettingsSection.APPEARANCE, SettingsSection.MAIL),
        listOf(SettingsSection.ABOUT),
    )

@Composable
internal fun SettingsScreen(
    section: SettingsSection?,
    accountAvailable: Boolean,
    displayName: String,
    username: String,
    onSignOutClick: () -> Unit,
    themeMode: ThemeMode,
    dynamicColor: Boolean,
    hue: Float,
    paletteStyle: PaletteStyle,
    materialStyle: MaterialStyle,
    mailPageSize: Int,
    onThemeModeChange: (ThemeMode) -> Unit,
    onDynamicColorChange: (Boolean) -> Unit,
    onHueChange: (Float) -> Unit,
    onHueChangeFinished: () -> Unit,
    onPaletteStyleChange: (PaletteStyle) -> Unit,
    onMaterialStyleChange: (MaterialStyle) -> Unit,
    onMailPageSizeChange: (Int) -> Unit,
    onSectionClick: (SettingsSection) -> Unit,
    onSectionReplace: (SettingsSection) -> Unit,
    onBackClick: () -> Unit,
) {
    val isWide = isWideSettingsLayout()
    val sectionGroups =
        if (accountAvailable) {
            settingsSectionGroups
        } else {
            settingsSectionGroups
                .map { group -> group.filterNot { it == SettingsSection.ACCOUNT } }
                .filter { it.isNotEmpty() }
        }
    val defaultSection =
        if (accountAvailable) {
            SettingsSection.ACCOUNT
        } else {
            SettingsSection.APPEARANCE
        }
    val allowedSection =
        section?.takeIf { accountAvailable || it != SettingsSection.ACCOUNT }
    var selectedSection by rememberSaveable(accountAvailable) {
        mutableStateOf(allowedSection ?: defaultSection)
    }
    var explicitSection by rememberSaveable { mutableStateOf<SettingsSection?>(null) }
    var wasWide by rememberSaveable { mutableStateOf(isWide) }

    val activeSelectedSection =
        selectedSection.takeIf { accountAvailable || it != SettingsSection.ACCOUNT }
            ?: defaultSection

    BackHandler(enabled = isWide, onBack = onBackClick)

    LaunchedEffect(isWide) {
        if (wasWide && !isWide) {
            val target = explicitSection
            if (target != null && target != section) {
                if (section == null) {
                    onSectionClick(target)
                } else {
                    onSectionReplace(target)
                }
            }
            explicitSection = null
        }

        if (!wasWide && isWide) {
            if (allowedSection != null) {
                selectedSection = allowedSection
            }
            explicitSection = null
        }

        wasWide = isWide
    }

    val content: @Composable (SettingsSection) -> Unit = { activeSection ->
        when (activeSection) {
            SettingsSection.ACCOUNT -> {
                AccountSettingsContent(
                    displayName = displayName,
                    username = username,
                    onSignOutClick = onSignOutClick,
                )
            }

            SettingsSection.APPEARANCE -> {
                AppearanceSettingsContent(
                    themeMode = themeMode,
                    dynamicColor = dynamicColor,
                    hue = hue,
                    paletteStyle = paletteStyle,
                    materialStyle = materialStyle,
                    onThemeModeChange = onThemeModeChange,
                    onDynamicColorChange = onDynamicColorChange,
                    onHueChange = onHueChange,
                    onHueChangeFinished = onHueChangeFinished,
                    onPaletteStyleChange = onPaletteStyleChange,
                    onMaterialStyleChange = onMaterialStyleChange,
                )
            }

            SettingsSection.MAIL -> {
                MailSettingsContent(
                    pageSize = mailPageSize,
                    onPageSizeChange = onMailPageSizeChange,
                )
            }

            SettingsSection.ABOUT -> {
                AboutSettingsContent()
            }
        }
    }

    if (isWide) {
        SettingsSplitPage(
            title = R.string.settings,
            onBackClick = onBackClick,
            tabs = {
                SettingsSectionList(
                    groups = sectionGroups,
                    selectedSection = activeSelectedSection,
                    onClick = { selected ->
                        selectedSection = selected
                        explicitSection = selected
                    },
                )
            },
        ) {
            content(activeSelectedSection)
        }
    } else {
        SettingsPage(
            title = allowedSection?.title ?: R.string.settings,
            onBackClick = onBackClick,
        ) {
            if (allowedSection == null) {
                SettingsSectionList(
                    groups = sectionGroups,
                    showDescription = true,
                    onClick = onSectionClick,
                )
            } else {
                content(allowedSection)
            }
        }
    }
}

@Composable
private fun SettingsSectionList(
    groups: List<List<SettingsSection>>,
    onClick: (SettingsSection) -> Unit,
    selectedSection: SettingsSection? = null,
    showDescription: Boolean = false,
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        groups.forEach { group ->
            SettingsGroup {
                group.forEachIndexed { index, section ->
                    val selected = section == selectedSection

                    SettingsSectionCard(
                        section = section,
                        selected = selected,
                        showDescription = showDescription,
                        type =
                            if (selected) {
                                SettingsCardType.EXTRA_LARGE
                            } else {
                                settingsCardType(index, group.size)
                            },
                        onClick = { onClick(section) },
                    )
                }
            }
        }
    }
}

@Composable
private fun SettingsSectionCard(
    section: SettingsSection,
    type: SettingsCardType,
    onClick: () -> Unit,
    selected: Boolean = false,
    showDescription: Boolean = false,
) {
    SettingsIconCard(
        icon = section.icon,
        iconTone = section.iconTone,
        title = stringResource(section.title),
        description =
            if (showDescription) {
                stringResource(section.description)
            } else {
                ""
            },
        type = type,
        selected = selected,
        onClick = onClick,
    )
}

@Composable
internal fun isWideSettingsLayout(): Boolean {
    val density = LocalDensity.current
    val widthDp =
        with(density) {
            LocalWindowInfo.current.containerSize.width
                .toDp()
        }

    return widthDp >= WIDE_SETTINGS_MIN_WIDTH_DP
}

private val WIDE_SETTINGS_MIN_WIDTH_DP = 1024.dp
