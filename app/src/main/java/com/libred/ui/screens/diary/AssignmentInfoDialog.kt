package com.libred.ui.screens.diary

import android.text.Html
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.libred.R
import com.libred.data.model.diary.AssignmentInfo
import com.libred.data.model.diary.AssignmentTypes
import com.libred.ui.components.getSubjectStringRes
import com.libred.ui.message
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun AssignmentInfoDialog(
    state: AssignmentDialogState,
    onDismiss: () -> Unit,
    onRetry: () -> Unit,
) {
    val errorText = state.error?.message()
    val title =
        stringResource(
            if (state.mark != null) {
                R.string.assignment_grade_info
            } else {
                R.string.assignment_info
            },
        )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier =
                Modifier
                    .padding(horizontal = 24.dp)
                    .widthIn(max = 560.dp)
                    .fillMaxWidth(),
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            tonalElevation = 6.dp,
        ) {
            Column(
                modifier =
                    Modifier
                        .verticalScroll(rememberScrollState())
                        .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.headlineSmall,
                        modifier = Modifier.weight(1f),
                    )

                    FilledIconButton(
                        onClick = onDismiss,
                        colors =
                            IconButtonDefaults.filledIconButtonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            ),
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.close),
                            contentDescription = stringResource(R.string.close),
                        )
                    }
                }

                when {
                    state.isLoading -> {
                        AssignmentFallbackHeader(state = state)

                        Box(
                            modifier =
                                Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 16.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            CircularProgressIndicator()
                        }
                    }

                    state.error != null -> {
                        AssignmentFallbackHeader(state = state)

                        Text(
                            text = errorText ?: stringResource(R.string.error_assignment_load_failed),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error,
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
                        ) {
                            TextButton(onClick = onDismiss) {
                                Text(stringResource(R.string.close))
                            }

                            TextButton(onClick = onRetry) {
                                Text(stringResource(R.string.retry))
                            }
                        }
                    }

                    state.info != null -> {
                        AssignmentInfoContent(
                            state = state,
                            info = state.info,
                            onDismiss = onDismiss,
                        )
                    }

                    else -> {
                        AssignmentFallbackHeader(state = state)
                    }
                }
            }
        }
    }
}

@Composable
private fun AssignmentFallbackHeader(state: AssignmentDialogState) {
    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        val name = state.fallbackName.trim()
        if (name.isNotBlank()) {
            InfoField(
                label = stringResource(assignmentNameLabel(state.typeId)),
                value = name,
            )
        }

        val subject = localizedSubject(state.fallbackSubject)
        if (subject.isNotBlank()) {
            InfoField(
                label = stringResource(R.string.subject),
                value = subject,
            )
        }
    }
}

@Composable
private fun AssignmentInfoContent(
    state: AssignmentDialogState,
    info: AssignmentInfo,
    onDismiss: () -> Unit,
) {
    val name = info.assignmentName.trim().ifBlank { state.fallbackName.trim() }
    val subject =
        localizedSubject(
            info.subjectGroup
                ?.name
                ?.trim()
                ?.takeIf { it.isNotBlank() }
                ?: state.fallbackSubject,
        )
    val teacher =
        info.teachers
            .map { it.name.trim() }
            .filter { it.isNotBlank() }
            .distinct()
            .joinToString(", ")
    val typeName = assignmentTypeName(state.typeId)
    val description = info.description?.let(::plainText).orEmpty()
    val attachments =
        info.attachments.mapNotNull { attachment ->
            attachment.originalFileName?.trim()?.takeIf { it.isNotBlank() }
                ?: attachment.name.trim().takeIf { it.isNotBlank() }
        }

    Column(
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (name.isNotBlank()) {
            InfoField(
                label = stringResource(assignmentNameLabel(state.typeId)),
                value = name,
            )
        }

        state.mark?.let { mark ->
            InfoField(
                label = stringResource(R.string.grade),
                value = mark.toString(),
            )
        }

        if (subject.isNotBlank()) {
            InfoField(
                label = stringResource(R.string.subject),
                value = subject,
            )
        }

        if (teacher.isNotBlank()) {
            InfoField(
                label = stringResource(R.string.assignment_teacher),
                value = teacher,
            )
        }

        if (info.date.isNotBlank()) {
            InfoField(
                label =
                    stringResource(
                        if (isDueDateAssignment(state.typeId)) {
                            R.string.assignment_due_date
                        } else {
                            R.string.assignment_lesson_date
                        },
                    ),
                value = formatFullDate(info.date),
            )
        }

        if (typeName != null) {
            InfoField(
                label = stringResource(R.string.assignment_type),
                value = typeName,
            )
        }

        if (description.isNotBlank()) {
            InfoField(
                label =
                    stringResource(
                        if (state.typeId == AssignmentTypes.HOMEWORK) {
                            R.string.assignment_teacher_comment
                        } else {
                            R.string.assignment_note
                        },
                    ),
                value = description,
            )
        }

        info.weight?.let { weight ->
            InfoField(
                label = stringResource(R.string.assignment_weight),
                value = weight.toString(),
            )
        }

        if (attachments.isNotEmpty()) {
            InfoField(
                label = stringResource(R.string.assignment_attachments),
                value = attachments.joinToString("\n"),
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End,
        ) {
            TextButton(onClick = onDismiss) {
                Text(stringResource(R.string.close))
            }
        }
    }
}

@Composable
private fun InfoField(
    label: String,
    value: String,
) {
    val fieldState = remember(value) { TextFieldState(value) }

    OutlinedTextField(
        state = fieldState,
        modifier = Modifier.fillMaxWidth(),
        label = {
            Text(label)
        },
        readOnly = true,
        lineLimits = TextFieldLineLimits.MultiLine(),
        shape = MaterialTheme.shapes.large,
    )
}

@Composable
private fun assignmentNameLabel(typeId: Int): Int =
    if (typeId == AssignmentTypes.HOMEWORK) {
        R.string.assignment_homework
    } else {
        R.string.assignment_topic
    }

private fun isDueDateAssignment(typeId: Int): Boolean =
    typeId == AssignmentTypes.HOMEWORK || typeId == AssignmentTypes.TEST

@Composable
private fun localizedSubject(rawSubject: String): String {
    val trimmed = rawSubject.trim()
    if (trimmed.isEmpty()) {
        return ""
    }

    val subject = trimmed.substringAfterLast('/').trim().ifEmpty { trimmed }
    val res = getSubjectStringRes(subject)

    return if (res != null) stringResource(res) else subject
}

@Composable
private fun assignmentTypeName(typeId: Int): String? =
    when (typeId) {
        1 -> stringResource(R.string.assignment_type_practice)
        2 -> stringResource(R.string.assignment_type_thematic)
        AssignmentTypes.HOMEWORK -> stringResource(R.string.assignment_type_homework)
        4 -> stringResource(R.string.assignment_type_control)
        5 -> stringResource(R.string.assignment_type_independent)
        6 -> stringResource(R.string.assignment_type_lab)
        7 -> stringResource(R.string.assignment_type_project)
        8 -> stringResource(R.string.assignment_type_dictation)
        9 -> stringResource(R.string.assignment_type_review)
        10 -> stringResource(R.string.assignment_type_lesson_answer)
        11 -> stringResource(R.string.assignment_type_opus)
        12 -> stringResource(R.string.assignment_type_narration)
        13 -> stringResource(R.string.assignment_type_pass)
        AssignmentTypes.TEST -> stringResource(R.string.assignment_type_test)
        15 -> stringResource(R.string.assignment_type_tkr)
        16 -> stringResource(R.string.assignment_type_dkr)
        else -> null
    }

private fun formatFullDate(isoDateTime: String): String =
    runCatching {
        LocalDate
            .parse(isoDateTime.take(10))
            .format(DateTimeFormatter.ofPattern("dd.MM.yyyy"))
    }.getOrDefault(isoDateTime.take(10))

private fun plainText(html: String): String =
    runCatching {
        Html.fromHtml(html, Html.FROM_HTML_MODE_LEGACY).toString().trim()
    }.getOrDefault(html.trim())
