package com.libred.ui.screens.settings

import android.content.pm.PackageManager
import android.os.Build
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.libred.R
import com.libred.ui.components.SettingsCardType
import com.libred.ui.components.SettingsGroup
import com.libred.ui.components.SettingsInfoCard

@Composable
internal fun AboutSettingsContent() {
    val context = LocalContext.current
    val versionName =
        remember(context) {
            runCatching {
                val packageInfo =
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        context.packageManager.getPackageInfo(
                            context.packageName,
                            PackageManager.PackageInfoFlags.of(0),
                        )
                    } else {
                        @Suppress("DEPRECATION")
                        context.packageManager.getPackageInfo(context.packageName, 0)
                    }

                packageInfo.versionName.orEmpty()
            }.getOrDefault("")
        }

    SettingsGroup {
        SettingsInfoCard(
            title = stringResource(R.string.app_name),
            description = stringResource(R.string.settings_about_app_description),
            type = SettingsCardType.SINGLE,
        )
    }

    Spacer(modifier = Modifier.height(16.dp))

    SettingsGroup {
        SettingsInfoCard(
            title = stringResource(R.string.settings_about_version),
            description = versionName,
            type = SettingsCardType.SINGLE,
        )
    }
}
