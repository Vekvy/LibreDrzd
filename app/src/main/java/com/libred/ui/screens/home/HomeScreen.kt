package com.libred.ui.screens.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.window.core.layout.WindowSizeClass.Companion.WIDTH_DP_EXPANDED_LOWER_BOUND
import androidx.window.core.layout.WindowSizeClass.Companion.WIDTH_DP_MEDIUM_LOWER_BOUND
import com.libred.R
import com.libred.ui.components.HomeCard
import com.libred.ui.theme.googleSansFlex

@Composable
fun HomeScreen(
    onDiaryClick: () -> Unit = {},
    onScheduleClick: () -> Unit = {},
    onMailClick: () -> Unit = {},
    onSettingsClick: () -> Unit = {},
) {
    val windowSizeClass = currentWindowAdaptiveInfoV2().windowSizeClass

    val columns =
        when {
            windowSizeClass.isWidthAtLeastBreakpoint(
                WIDTH_DP_EXPANDED_LOWER_BOUND,
            ) -> 3

            windowSizeClass.isWidthAtLeastBreakpoint(
                WIDTH_DP_MEDIUM_LOWER_BOUND,
            ) -> 2

            else -> 1
        }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        text = stringResource(R.string.app_name),
                        style =
                            MaterialTheme.typography.headlineMedium.copy(
                                fontFamily = googleSansFlex(round = 100f, weight = 600),
                            ),
                    )
                },
                actions = {
                    FilledIconButton(
                        onClick = onSettingsClick,
                        colors =
                            IconButtonDefaults.filledIconButtonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            ),
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.settings_fill),
                            contentDescription = stringResource(R.string.settings),
                        )
                    }
                },
            )
        },
    ) { innerPadding ->
        BoxWithConstraints(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(24.dp),
        ) {
            val spacing = 16.dp
            val cardWidth = (maxWidth - spacing * (columns - 1)) / columns

            FlowRow(
                maxItemsInEachRow = columns,
                horizontalArrangement = Arrangement.spacedBy(spacing),
                verticalArrangement = Arrangement.spacedBy(spacing),
            ) {
                HomeCard(
                    modifier = Modifier.width(cardWidth),
                    icon = R.drawable.book_ribbon_fill,
                    title = R.string.diary,
                    description = R.string.diary_description,
                    actionDescription = R.string.diary_action,
                    onClick = onDiaryClick,
                )

                HomeCard(
                    modifier = Modifier.width(cardWidth),
                    icon = R.drawable.calendar_month_fill,
                    title = R.string.schedule,
                    description = R.string.schedule_description,
                    actionDescription = R.string.schedule_action,
                    onClick = onScheduleClick,
                )

                HomeCard(
                    modifier = Modifier.width(cardWidth),
                    icon = R.drawable.stacked_email_fill,
                    title = R.string.mail,
                    description = R.string.mail_description,
                    actionDescription = R.string.mail_action,
                    onClick = onMailClick,
                )
            }
        }
    }
}
