package com.libred.ui.screens.mail

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.libred.R
import com.libred.data.error.AppError
import com.libred.data.model.mail.MailMessage
import com.libred.ui.components.AppTopBar
import com.libred.ui.components.LoadErrorState
import com.libred.ui.components.settingsCardShape
import com.libred.ui.components.settingsCardType
import com.libred.ui.message
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun MailScreen(
    state: MailUiState,
    onBackClick: () -> Unit,
    onRetry: () -> Unit,
    onLoadMore: () -> Unit,
    onRetryLoadMore: () -> Unit,
) {
    Scaffold(
        topBar = {
            AppTopBar(
                title = { Text(stringResource(R.string.mail)) },
                onBackClick = onBackClick,
            )
        },
    ) { innerPadding ->
        Box(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
        ) {
            when {
                state.messages.isNotEmpty() -> {
                    MailContent(
                        state = state,
                        onLoadMore = onLoadMore,
                        onRetryLoadMore = onRetryLoadMore,
                        modifier = Modifier.fillMaxSize(),
                    )
                }

                state.isLoading -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center),
                    )
                }

                state.error != null -> {
                    MailError(
                        error = state.error,
                        onRetry = onRetry,
                        modifier = Modifier.align(Alignment.Center),
                    )
                }

                state.hasLoaded -> {
                    MailEmpty(
                        modifier = Modifier.align(Alignment.Center),
                    )
                }

                else -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center),
                    )
                }
            }
        }
    }
}

@Composable
private fun MailContent(
    state: MailUiState,
    onLoadMore: () -> Unit,
    onRetryLoadMore: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val listState = rememberLazyListState()
    val shouldLoadMore by
        remember(listState) {
            derivedStateOf {
                val layoutInfo = listState.layoutInfo
                val lastVisibleIndex = layoutInfo.visibleItemsInfo.lastOrNull()?.index ?: -1
                val totalItems = layoutInfo.totalItemsCount

                totalItems > 0 && lastVisibleIndex >= totalItems - LOAD_MORE_THRESHOLD
            }
        }

    LaunchedEffect(
        shouldLoadMore,
        state.hasMore,
        state.isLoadingMore,
        state.loadMoreError,
    ) {
        if (shouldLoadMore &&
            state.hasMore &&
            !state.isLoadingMore &&
            state.loadMoreError == null
        ) {
            onLoadMore()
        }
    }

    Box(
        modifier = modifier,
        contentAlignment = Alignment.TopCenter,
    ) {
        LazyColumn(
            state = listState,
            modifier =
                Modifier
                    .fillMaxHeight()
                    .widthIn(max = 720.dp)
                    .fillMaxWidth(),
            contentPadding =
                PaddingValues(
                    start = 12.dp,
                    top = 8.dp,
                    end = 12.dp,
                    bottom = 24.dp,
                ),
            verticalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            itemsIndexed(
                items = state.messages,
                key = { _, message -> message.id },
            ) { index, message ->
                MailRow(
                    message = message,
                    shape =
                        settingsCardShape(
                            settingsCardType(index, state.messages.size),
                        ),
                )
            }

            if (state.isLoadingMore) {
                item(key = "loading-more") {
                    Box(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(24.dp),
                            strokeWidth = 2.dp,
                        )
                    }
                }
            } else if (state.loadMoreError != null) {
                item(key = "load-more-error") {
                    Column(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Text(
                            text = state.loadMoreError.message(),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.error,
                        )

                        Button(onClick = onRetryLoadMore) {
                            Text(stringResource(R.string.retry))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MailRow(
    message: MailMessage,
    shape: Shape,
    modifier: Modifier = Modifier,
) {
    val sender =
        displaySenderName(message.author)
            .ifBlank { stringResource(R.string.mail_unknown_sender) }
    val subject =
        message.subject
            ?.trim()
            .orEmpty()
            .ifBlank { stringResource(R.string.mail_no_subject) }
    val date =
        remember(message.sent) {
            formatMailDate(message.sent)
        }

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = shape,
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
    ) {
        Row(
            modifier =
                Modifier.padding(
                    start = 16.dp,
                    top = 14.dp,
                    end = 16.dp,
                    bottom = 14.dp,
                ),
            horizontalArrangement = Arrangement.spacedBy(16.dp),
            verticalAlignment = Alignment.Top,
        ) {
            MailAvatar(sender = sender)

            Column(
                modifier = Modifier.weight(1f),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.Top,
                ) {
                    Text(
                        text = sender,
                        modifier =
                            Modifier
                                .weight(1f)
                                .alignByBaseline(),
                        style =
                            MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.SemiBold,
                            ),
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )

                    if (date.isNotEmpty()) {
                        Text(
                            text = date,
                            modifier =
                                Modifier
                                    .alignByBaseline()
                                    .offset(y = (-4).dp)
                                    .padding(start = 8.dp),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }

                Spacer(
                    modifier = Modifier.height(2.dp),
                )

                Text(
                    text = subject,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

@Composable
private fun MailAvatar(
    sender: String,
    modifier: Modifier = Modifier,
) {
    val initial =
        remember(sender) {
            sender
                .trim()
                .firstOrNull()
                ?.uppercaseChar()
                ?.toString()
                ?: "?"
        }

    Box(
        modifier =
            modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primaryContainer),
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = initial,
            modifier = Modifier.clearAndSetSemantics {},
            style =
                MaterialTheme.typography.titleMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                ),
            color = MaterialTheme.colorScheme.onPrimaryContainer,
        )
    }
}

@Composable
private fun MailEmpty(modifier: Modifier = Modifier) {
    Text(
        text = stringResource(R.string.mail_empty),
        modifier = modifier.padding(24.dp),
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}

@Composable
private fun MailError(
    error: AppError?,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LoadErrorState(
        title = stringResource(R.string.mail_load_error),
        message =
            error
                ?.takeUnless { it == AppError.MAIL_LOAD_FAILED }
                ?.message(),
        onRetry = onRetry,
        modifier = modifier,
    )
}

private fun displaySenderName(author: String?): String =
    author
        ?.trim()
        ?.replace(SCHOOL_SUFFIX_PATTERN, "")
        ?.trim()
        .orEmpty()

private fun formatMailDate(isoDateTime: String?): String {
    val datePart = isoDateTime?.trim()?.take(10).orEmpty()
    if (datePart.length < 10) {
        return datePart
    }

    return runCatching {
        val date = LocalDate.parse(datePart)
        val locale = Locale.getDefault()
        val pattern =
            if (date.year == LocalDate.now().year) {
                "d MMM"
            } else {
                "dd.MM.yy"
            }

        date.format(DateTimeFormatter.ofPattern(pattern, locale))
    }.getOrDefault(datePart)
}

private const val LOAD_MORE_THRESHOLD = 4
private val SCHOOL_SUFFIX_PATTERN = Regex("""\s*\([^()]*\)\s*$""")
