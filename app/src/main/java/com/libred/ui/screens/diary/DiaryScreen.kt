package com.libred.ui.screens.diary

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.HorizontalFloatingToolbar
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.libred.R
import com.libred.data.error.AppError
import com.libred.data.model.diary.Assignment
import com.libred.data.model.diary.DiaryAttachment
import com.libred.data.model.diary.DiaryData
import com.libred.data.model.diary.DiaryWeek
import com.libred.data.model.diary.PastAssignment
import com.libred.ui.components.AppTopBar
import com.libred.ui.components.DaySection
import com.libred.ui.components.LoadErrorState
import com.libred.ui.message
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun DiaryScreen(
    state: DiaryUiState,
    onBackClick: () -> Unit,
    onRetry: () -> Unit,
    onPreviousWeekClick: () -> Unit,
    onCurrentWeekClick: () -> Unit,
    onNextWeekClick: () -> Unit,
    onAssignmentClick: (Assignment, String) -> Unit,
    onPastAssignmentClick: (PastAssignment) -> Unit,
    onAssignmentDismiss: () -> Unit,
    onAssignmentRetry: () -> Unit,
    onAttachmentClick: (List<DiaryAttachment>) -> Unit,
    onAttachmentDismiss: () -> Unit,
    onAttachmentDownload: (DiaryAttachment) -> Unit,
    onAttachmentPreview: (DiaryAttachment) -> Unit,
    onAttachmentPreviewDismiss: () -> Unit,
    onAttachmentPermissionDenied: () -> Unit,
    onAttachmentNoticeConsumed: () -> Unit,
) {
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val errorText = state.error?.message()
    var pendingDownload by remember { mutableStateOf<DiaryAttachment?>(null) }
    val storagePermissionLauncher =
        rememberLauncherForActivityResult(
            contract = ActivityResultContracts.RequestPermission(),
        ) { granted ->
            val attachment = pendingDownload
            pendingDownload = null

            if (granted && attachment != null) {
                onAttachmentDownload(attachment)
            } else if (!granted) {
                onAttachmentPermissionDenied()
            }
        }
    val onDownloadClick: (DiaryAttachment) -> Unit = { attachment ->
        val needsStoragePermission =
            Build.VERSION.SDK_INT < Build.VERSION_CODES.Q &&
                ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.WRITE_EXTERNAL_STORAGE,
                ) != PackageManager.PERMISSION_GRANTED

        if (needsStoragePermission) {
            pendingDownload = attachment
            storagePermissionLauncher.launch(Manifest.permission.WRITE_EXTERNAL_STORAGE)
        } else {
            onAttachmentDownload(attachment)
        }
    }

    LaunchedEffect(errorText, state.data) {
        if (state.data != null && errorText != null) {
            snackbarHostState.showSnackbar(errorText)
        }
    }

    val savedLocation =
        (state.attachmentDialog?.notice as? AttachmentNotice.Saved)?.location
    val savedMessage =
        if (savedLocation != null) {
            stringResource(R.string.attachment_saved, savedLocation)
        } else {
            null
        }
    LaunchedEffect(savedLocation) {
        if (savedLocation != null) {
            Toast
                .makeText(
                    context,
                    savedMessage,
                    Toast.LENGTH_LONG,
                ).show()
            onAttachmentNoticeConsumed()
        }
    }

    Scaffold(
        snackbarHost = {
            SnackbarHost(snackbarHostState)
        },
        topBar = {
            AppTopBar(
                title = { Text(stringResource(R.string.diary)) },
                onBackClick = onBackClick,
                subtitle = {
                    AnimatedContent(
                        targetState = state.data?.week,
                        contentKey = { it?.weekStart },
                        transitionSpec = {
                            fadeIn(tween(200)) togetherWith fadeOut(tween(200))
                        },
                        label = "diarySubtitleTransition",
                    ) { week ->
                        if (week != null) {
                            val subtitle = diarySubtitle(week)

                            if (subtitle.isNotEmpty()) {
                                Text(
                                    text = subtitle,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                            }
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
                        onAssignmentClick = onAssignmentClick,
                        onPastAssignmentClick = onPastAssignmentClick,
                        onAttachmentClick = onAttachmentClick,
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

            AnimatedVisibility(
                visible = state.isLoading && state.data != null,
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

            if (state.data != null) {
                HorizontalFloatingToolbar(
                    expanded = true,
                    modifier =
                        Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 16.dp),
                ) {
                    IconButton(onClick = onPreviousWeekClick) {
                        Icon(
                            painter = painterResource(R.drawable.arrow_back_rtl),
                            contentDescription = stringResource(R.string.previous_week),
                        )
                    }

                    AnimatedVisibility(
                        visible = !state.isCurrentWeek,
                        enter =
                            fadeIn(tween(250)) +
                                expandHorizontally(
                                    animationSpec = tween(250),
                                    expandFrom = Alignment.CenterHorizontally,
                                ),
                        exit =
                            fadeOut(tween(200)) +
                                shrinkHorizontally(
                                    animationSpec = tween(200),
                                    shrinkTowards = Alignment.CenterHorizontally,
                                ),
                    ) {
                        FilledIconButton(onClick = onCurrentWeekClick) {
                            Icon(
                                painter = painterResource(R.drawable.calendar_month_fill),
                                contentDescription = stringResource(R.string.current_week),
                            )
                        }
                    }

                    IconButton(onClick = onNextWeekClick) {
                        Icon(
                            painter = painterResource(R.drawable.arrow_forward_rtl),
                            contentDescription = stringResource(R.string.next_week),
                        )
                    }
                }
            }
        }
    }

    state.assignmentDialog?.let { dialogState ->
        AssignmentInfoDialog(
            state = dialogState,
            onDismiss = onAssignmentDismiss,
            onRetry = onAssignmentRetry,
        )
    }

    state.attachmentDialog?.let { dialogState ->
        AttachmentInfoDialog(
            state = dialogState,
            onDismiss = onAttachmentDismiss,
            onDownload = onDownloadClick,
            onPreview = onAttachmentPreview,
        )
    }

    state.attachmentPreview?.let { previewState ->
        AttachmentPreviewDialog(
            preview = previewState,
            onDismiss = onAttachmentPreviewDismiss,
        )
    }
}

@Composable
private fun DiaryContent(
    data: DiaryData,
    onAssignmentClick: (Assignment, String) -> Unit,
    onPastAssignmentClick: (PastAssignment) -> Unit,
    onAttachmentClick: (List<DiaryAttachment>) -> Unit,
    modifier: Modifier = Modifier,
) {
    AnimatedContent(
        targetState = data,
        modifier = modifier,
        contentKey = { it.week.weekStart },
        transitionSpec = {
            val direction =
                if (targetState.week.weekStart >= initialState.week.weekStart) {
                    1
                } else {
                    -1
                }

            (
                fadeIn(tween(300)) +
                    slideInHorizontally(tween(300)) { fullWidth -> direction * fullWidth / 4 }
            ) togetherWith (
                fadeOut(tween(300)) +
                    slideOutHorizontally(tween(300)) { fullWidth -> -direction * fullWidth / 4 }
            )
        },
        label = "diaryWeekTransition",
    ) { weekData ->
        DiaryWeekList(
            data = weekData,
            onAssignmentClick = onAssignmentClick,
            onPastAssignmentClick = onPastAssignmentClick,
            onAttachmentClick = onAttachmentClick,
            modifier = Modifier.fillMaxSize(),
        )
    }
}

@Composable
private fun DiaryWeekList(
    data: DiaryData,
    onAssignmentClick: (Assignment, String) -> Unit,
    onPastAssignmentClick: (PastAssignment) -> Unit,
    onAttachmentClick: (List<DiaryAttachment>) -> Unit,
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

    LazyColumn(
        modifier = modifier,
        state = listState,
        contentPadding =
            PaddingValues(
                start = 16.dp,
                top = 16.dp,
                end = 16.dp,
                bottom = 96.dp,
            ),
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
                    onAssignmentClick = onAssignmentClick,
                    onAttachmentClick = onAttachmentClick,
                )
            }
        }

        if (data.pastMandatory.isNotEmpty()) {
            item {
                PastMandatorySection(
                    assignments = data.pastMandatory,
                    onAssignmentClick = onPastAssignmentClick,
                )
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
private fun PastMandatorySection(
    assignments: List<PastAssignment>,
    onAssignmentClick: (PastAssignment) -> Unit,
) {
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
                PastMandatoryItem(
                    assignment = assignment,
                    onClick = { onAssignmentClick(assignment) },
                )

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
private fun PastMandatoryItem(
    assignment: PastAssignment,
    onClick: () -> Unit,
) {
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .clickable(
                    enabled = assignment.id > 0,
                    role = Role.Button,
                    onClick = onClick,
                ).padding(horizontal = 16.dp, vertical = 14.dp),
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
    LoadErrorState(
        title = stringResource(R.string.diary_load_error),
        message =
            error
                ?.takeUnless { it == AppError.DIARY_LOAD_FAILED }
                ?.message(),
        onRetry = onRetry,
        modifier = modifier,
    )
}

private fun formatDate(isoDateTime: String): String =
    runCatching {
        LocalDate
            .parse(isoDateTime.take(10))
            .format(DateTimeFormatter.ofPattern("dd.MM"))
    }.getOrDefault(isoDateTime.take(10))

private val TERM_PATTERN = Regex("""^(\d+)\s+четверть$""", RegexOption.IGNORE_CASE)
