package com.libred.ui.screens.diary

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonColors
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.libred.R
import com.libred.data.error.AppError
import com.libred.data.model.diary.DiaryData
import com.libred.data.model.diary.DiaryWeek
import com.libred.data.model.diary.PastAssignment
import com.libred.ui.components.DaySection
import com.libred.ui.message
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun DiaryScreen(
    state: DiaryUiState,
    onBackClick: () -> Unit,
    onRetry: () -> Unit,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    val errorText = state.error?.message()

    LaunchedEffect(errorText, state.data) {
        if (state.data != null && errorText != null) {
            snackbarHostState.showSnackbar(errorText)
        }
    }

    Scaffold(
        snackbarHost = {
            SnackbarHost(snackbarHostState)
        },
        topBar = {
            TopAppBar(
                navigationIcon = {
                    FilledIconButton(
                        onClick = { onBackClick() },
                        modifier = Modifier.padding(start = 16.dp),
                        colors =
                            IconButtonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                disabledContainerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                disabledContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            ),
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.arrow_back_rtl),
                            contentDescription = stringResource(R.string.back),
                        )
                    }
                },
                title = {
                    Text(
                        text = stringResource(R.string.diary),
                        modifier = Modifier.padding(start = 8.dp),
                    )
                },
                subtitle = {
                    state.data?.week?.let { week ->
                        val subtitle = diarySubtitle(week)

                        if (subtitle.isNotEmpty()) {
                            Text(
                                text = subtitle,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.padding(start = 8.dp),
                            )
                        }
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
            when {
                state.data != null -> {
                    DiaryContent(
                        data = state.data,
                        modifier = Modifier.fillMaxSize(),
                    )
                }

                state.isLoading -> {
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center),
                    )
                }

                else -> {
                    DiaryError(
                        error = state.error,
                        onRetry = onRetry,
                        modifier = Modifier.align(Alignment.Center),
                    )
                }
            }

            if (state.isLoading && state.data != null) {
                LinearProgressIndicator(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .align(Alignment.TopCenter),
                )
            }
        }
    }
}

@Composable
private fun DiaryContent(
    data: DiaryData,
    modifier: Modifier = Modifier,
) {
    val todayIndex =
        remember(data.week.weekDays) {
            val today = LocalDate.now()

            data.week.weekDays.indexOfFirst { day ->
                runCatching {
                    LocalDate.parse(day.date.take(10))
                }.getOrNull() == today
            }
        }
    val listState =
        rememberLazyListState(
            initialFirstVisibleItemIndex = todayIndex.coerceAtLeast(0),
        )
    var didAutoScroll by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(todayIndex, data.week.weekStart) {
        if (!didAutoScroll && todayIndex >= 0) {
            listState.scrollToItem(todayIndex)
            didAutoScroll = true
        }
    }

    LazyColumn(
        modifier = modifier,
        state = listState,
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        if (data.week.weekDays.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = MaterialTheme.shapes.extraLarge,
                    colors =
                        CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceContainer,
                        ),
                ) {
                    Text(
                        text = stringResource(R.string.diary_empty),
                        modifier = Modifier.padding(24.dp),
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        } else {
            items(data.week.weekDays) { day ->
                DaySection(
                    day = day,
                    attachments = data.attachments,
                )
            }
        }

        if (data.pastMandatory.isNotEmpty()) {
            item {
                PastMandatorySection(assignments = data.pastMandatory)
            }
        }
    }
}

@Composable
private fun diarySubtitle(week: DiaryWeek): String {
    val term = diaryTermName(week.termName)
    val weekStart = formatDate(week.weekStart)
    val weekEnd = formatDate(week.weekEnd)

    return if (term.isNotEmpty()) {
        stringResource(R.string.diary_subtitle, term, weekStart, weekEnd)
    } else {
        stringResource(R.string.diary_week_range, weekStart, weekEnd)
    }
}

@Composable
private fun diaryTermName(termName: String): String {
    val trimmed = termName.trim()
    val match = TERM_PATTERN.matchEntire(trimmed)

    return when {
        match != null -> stringResource(R.string.diary_term, match.groupValues[1])
        else -> trimmed
    }
}

@Composable
private fun PastMandatorySection(assignments: List<PastAssignment>) {
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = stringResource(R.string.past_mandatory),
            style = MaterialTheme.typography.titleLarge,
            modifier = Modifier.padding(start = 8.dp),
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.extraLarge,
            colors =
                CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                ),
        ) {
            assignments.forEachIndexed { index, assignment ->
                PastMandatoryItem(assignment = assignment)

                if (index != assignments.lastIndex) {
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 16.dp),
                        color = MaterialTheme.colorScheme.outlineVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun PastMandatoryItem(assignment: PastAssignment) {
    Column(
        modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = assignment.subjectName,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.weight(1f),
            )

            assignment.dueDate?.let { dueDate ->
                Text(
                    text = formatDate(dueDate),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Text(
            text = assignment.assignmentName.trim(),
            style = MaterialTheme.typography.bodyMedium,
            maxLines = 4,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
private fun DiaryError(
    error: AppError?,
    onRetry: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier.padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Text(
            text = stringResource(R.string.diary_load_error),
            style = MaterialTheme.typography.titleMedium,
        )

        if (error != null) {
            Text(
                text = error.message(),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.error,
            )
        }

        Button(onClick = onRetry) {
            Text(stringResource(R.string.retry))
        }
    }
}

private fun formatDate(isoDateTime: String): String =
    runCatching {
        LocalDate
            .parse(isoDateTime.take(10))
            .format(DateTimeFormatter.ofPattern("dd.MM"))
    }.getOrDefault(isoDateTime.take(10))

private val TERM_PATTERN = Regex("""^(\d+)\s+четверть$""", RegexOption.IGNORE_CASE)
