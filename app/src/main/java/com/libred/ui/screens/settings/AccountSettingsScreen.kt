package com.libred.ui.screens.settings

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.libred.R
import com.libred.ui.components.SettingsButtonCard
import com.libred.ui.components.SettingsCardType
import com.libred.ui.components.SettingsGroup
import com.libred.ui.components.SettingsIconCard
import com.libred.ui.theme.SettingsIconTone

@Composable
internal fun AccountSettingsContent(
    displayName: String,
    username: String,
    onSignOutClick: () -> Unit,
) {
    val title =
        displayName.ifBlank {
            username.ifBlank {
                stringResource(R.string.settings_account)
            }
        }
    val description =
        if (username.isNotBlank() && username != title) {
            "${stringResource(R.string.username)}: $username"
        } else {
            ""
        }

    SettingsGroup {
        SettingsIconCard(
            icon = R.drawable.account_circle_fill,
            iconTone = SettingsIconTone.PINK,
            title = title,
            description = description,
            type = SettingsCardType.SINGLE,
        )
    }

    Spacer(modifier = Modifier.height(16.dp))

    SettingsGroup {
        SettingsButtonCard(
            title = stringResource(R.string.sign_out),
            description = stringResource(R.string.sign_out_description),
            type = SettingsCardType.SINGLE,
            titleColor = MaterialTheme.colorScheme.error,
            onClick = onSignOutClick,
        )
    }
}
