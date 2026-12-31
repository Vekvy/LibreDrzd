package com.libred.ui.screens.settings

import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.libred.R
import com.libred.data.settings.MailPageSize
import com.libred.ui.components.SettingsCardType
import com.libred.ui.components.SettingsGroup
import com.libred.ui.components.SettingsSectionHeader
import com.libred.ui.components.SettingsSliderCard
import com.libred.ui.components.SettingsSliderStyle
import kotlin.math.roundToInt

@Composable
internal fun MailSettingsContent(
    pageSize: Int,
    onPageSizeChange: (Int) -> Unit,
) {
    SettingsSectionHeader(title = R.string.settings_mail_loading)

    SettingsGroup {
        SettingsSliderCard(
            title = stringResource(R.string.settings_mail_page_size),
            description = stringResource(R.string.settings_mail_page_size_description),
            value = pageSize.toFloat(),
            valueText = stringResource(R.string.mail_page_size_option, pageSize),
            onValueChange = { value -> onPageSizeChange(value.roundToInt()) },
            valueRange = MailPageSize.MIN.toFloat()..MailPageSize.MAX.toFloat(),
            steps = MailPageSize.INTERIOR_STEPS,
            style = SettingsSliderStyle.DEFAULT,
            type = SettingsCardType.SINGLE,
        )
    }
}
