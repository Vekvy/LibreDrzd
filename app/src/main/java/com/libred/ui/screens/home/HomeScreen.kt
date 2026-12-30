package com.libred.ui.screens.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.adaptive.currentWindowAdaptiveInfoV2
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.window.core.layout.WindowSizeClass.Companion.WIDTH_DP_MEDIUM_LOWER_BOUND
import com.libred.R
import com.libred.data.error.AppError
import com.libred.ui.components.AppTopBar
import com.libred.ui.components.HomeCard
import com.libred.ui.message

@Composable
fun HomeScreen(
    restoreError: AppError? = null,
    isRestoring: Boolean = false,
    actionsEnabled: Boolean = true,
    onRetryRestore: () -> Unit = {},
    onDiaryClick: () -> Unit = {},
    onMailClick: () -> Unit = {},
    onSettingsClick: () -> Unit = {},
) {
    val windowSizeClass = currentWindowAdaptiveInfoV2().windowSizeClass
    var lastRestoreError by remember { mutableStateOf<AppError?>(null) }

    LaunchedEffect(restoreError) {
        if (restoreError != null) {
            lastRestoreError = restoreError
        }
    }

    val displayedRestoreError = restoreError ?: lastRestoreError

    val columns =
        if (windowSizeClass.isWidthAtLeastBreakpoint(
                WIDTH_DP_MEDIUM_LOWER_BOUND,
            )
        ) {
            2
        } else {
            1
        }

    Scaffold(
        topBar = {
            AppTopBar(
                title = { Text(stringResource(R.string.app_name)) },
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
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
        ) {
            BoxWithConstraints(
                modifier = Modifier.fillMaxSize(),
            ) {
                val horizontalPadding = 24.dp
                val spacing = 16.dp
                val contentWidth =
                    (maxWidth - horizontalPadding * 2)
                        .coerceAtLeast(0.dp)
                val cardWidth =
                    ((contentWidth - spacing * (columns - 1)) / columns)
                        .coerceAtMost(480.dp)

                Column(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = horizontalPadding, vertical = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    AnimatedVisibility(
                        visible = restoreError != null,
                        modifier = Modifier.fillMaxWidth(),
                        enter =
                            fadeIn(tween(300)) +
                                expandVertically(
                                    animationSpec = tween(300),
                                    expandFrom = Alignment.Top,
                                ),
                        exit =
                            fadeOut(tween(200)) +
                                shrinkVertically(
                                    animationSpec = tween(200),
                                    shrinkTowards = Alignment.Top,
                                ),
                    ) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            if (displayedRestoreError != null) {
                                HomeRestoreError(
                                    error = displayedRestoreError,
                                    isRetrying = isRestoring,
                                    onRetry = onRetryRestore,
                                    modifier =
                                        Modifier
                                            .widthIn(max = 520.dp)
                                            .fillMaxWidth(),
                                )
                            }

                            Spacer(modifier = Modifier.height(24.dp))
                        }
                    }

                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        maxItemsInEachRow = columns,
                        horizontalArrangement =
                            Arrangement.spacedBy(
                                spacing,
                                Alignment.CenterHorizontally,
                            ),
                        verticalArrangement = Arrangement.spacedBy(spacing),
                    ) {
                        HomeCard(
                            modifier = Modifier.width(cardWidth),
                            icon = R.drawable.book_ribbon_fill,
                            title = R.string.diary,
                            description = R.string.diary_description,
                            actionDescription = R.string.diary_action,
                            enabled = actionsEnabled,
                            onClick = onDiaryClick,
                        )

                        HomeCard(
                            modifier = Modifier.width(cardWidth),
                            icon = R.drawable.stacked_email_fill,
                            title = R.string.mail,
                            description = R.string.mail_description,
                            actionDescription = R.string.mail_action,
                            enabled = actionsEnabled,
                            onClick = onMailClick,
                        )
                    }
                }
            }

            AnimatedVisibility(
                visible = isRestoring && restoreError == null,
                modifier = Modifier.align(Alignment.TopCenter),
                enter = fadeIn(tween(300)),
                exit = fadeOut(tween(300)),
            ) {
                LinearProgressIndicator(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .height(6.dp),
                )
            }
        }
    }
}

@Composable
private fun HomeRestoreError(
    error: AppError,
    isRetrying: Boolean,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Card(
        modifier = modifier,
        shape = MaterialTheme.shapes.extraLarge,
        colors =
            CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
            ),
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Box(
                modifier =
                    Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.errorContainer),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    painter = painterResource(R.drawable.cloud_off),
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.size(28.dp),
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            Text(
                text = error.message(),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                onClick = onRetry,
                enabled = !isRetrying,
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .heightIn(min = 52.dp),
            ) {
                if (isRetrying) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = LocalContentColor.current,
                    )
                } else {
                    Icon(
                        painter = painterResource(R.drawable.refresh),
                        contentDescription = null,
                        modifier = Modifier.size(20.dp),
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = stringResource(R.string.retry),
                    style = MaterialTheme.typography.titleMedium,
                )
            }
        }
    }
}
