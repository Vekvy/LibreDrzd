package com.libred.ui.components

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Badge
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.libred.R
import com.libred.data.model.diary.Assignment
import com.libred.data.model.diary.AssignmentTypes
import com.libred.data.model.diary.DiaryAttachment
import com.libred.data.model.diary.Lesson
import com.libred.data.model.diary.WeekDay
import com.libred.data.storage.displayName
import com.libred.ui.theme.googleSansFlex
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun DaySection(
    day: WeekDay,
    attachments: Map<Int, List<DiaryAttachment>> = emptyMap(),
    onAssignmentClick: (Assignment, String) -> Unit = { _, _ -> },
    onAttachmentClick: (List<DiaryAttachment>) -> Unit = {},
) {
    val date =
        remember(day.date) {
            runCatching {
                LocalDate.parse(day.date.take(10))
            }.getOrNull()
        }
    val isToday = date == LocalDate.now()

    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Column(
            modifier = Modifier.padding(start = 8.dp),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Text(
                    text = date?.format(DateTimeFormatter.ofPattern("dd.MM")) ?: day.date.take(10),
                    style =
                        MaterialTheme.typography.titleLarge.copy(
                            fontFamily = googleSansFlex(100f, 800, 115f),
                        ),
                )

                if (isToday) {
                    Badge(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary,
                    ) {
                        Text(
                            text = stringResource(R.string.today),
                            style = MaterialTheme.typography.bodyMedium,
                        )
                    }
                }
            }

            if (date != null) {
                Text(
                    text = getDayName(date.dayOfWeek),
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = MaterialTheme.shapes.extraLarge,
            colors =
                CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainer,
                ),
        ) {
            BoxWithConstraints(
                modifier = Modifier.fillMaxWidth(),
            ) {
                if (maxWidth >= WIDE_TABLE_MIN_WIDTH) {
                    WideLessonTable(
                        day = day,
                        attachments = attachments,
                        tableWidth = maxOf(maxWidth, WIDE_TABLE_MIN_WIDTH),
                        onAssignmentClick = onAssignmentClick,
                        onAttachmentClick = onAttachmentClick,
                    )
                } else {
                    CompactLessonTable(
                        day = day,
                        attachments = attachments,
                        onAssignmentClick = onAssignmentClick,
                        onAttachmentClick = onAttachmentClick,
                    )
                }
            }
        }
    }
}

@Composable
private fun WideLessonTable(
    day: WeekDay,
    attachments: Map<Int, List<DiaryAttachment>>,
    tableWidth: Dp,
    onAssignmentClick: (Assignment, String) -> Unit,
    onAttachmentClick: (List<DiaryAttachment>) -> Unit,
) {
    Box(
        modifier = Modifier.horizontalScroll(rememberScrollState()),
    ) {
        Column(
            modifier = Modifier.width(tableWidth),
        ) {
            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                        .padding(horizontal = 12.dp, vertical = 12.dp),
            ) {
                TableCell(
                    text = stringResource(R.string.lesson),
                    width = 72.dp,
                )

                TableCell(
                    text = stringResource(R.string.subject),
                    width = 150.dp,
                )

                TableCell(
                    text = stringResource(R.string.assignment),
                    modifier = Modifier.weight(1f),
                )

                TableCell(
                    text = stringResource(R.string.grade),
                    width = 80.dp,
                    textAlign = TextAlign.Center,
                )
            }

            HorizontalDivider(
                color = MaterialTheme.colorScheme.outlineVariant,
            )

            day.lessons.forEachIndexed { index, lesson ->
                LessonItem(
                    lesson = lesson,
                    attachments = attachments,
                    onAssignmentClick = onAssignmentClick,
                    onAttachmentClick = onAttachmentClick,
                )

                if (index != day.lessons.lastIndex) {
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 12.dp),
                        color = MaterialTheme.colorScheme.outlineVariant,
                    )
                }
            }
        }
    }
}

@Composable
private fun CompactLessonTable(
    day: WeekDay,
    attachments: Map<Int, List<DiaryAttachment>>,
    onAssignmentClick: (Assignment, String) -> Unit,
    onAttachmentClick: (List<DiaryAttachment>) -> Unit,
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
    ) {
        day.lessons.forEachIndexed { index, lesson ->
            CompactLessonItem(
                lesson = lesson,
                attachments = attachments,
                onAssignmentClick = onAssignmentClick,
                onAttachmentClick = onAttachmentClick,
            )

            if (index != day.lessons.lastIndex) {
                HorizontalDivider(
                    modifier = Modifier.padding(horizontal = 16.dp),
                    color = MaterialTheme.colorScheme.outlineVariant,
                )
            }
        }
    }
}

@Composable
private fun CompactLessonItem(
    lesson: Lesson,
    attachments: Map<Int, List<DiaryAttachment>> = emptyMap(),
    onAssignmentClick: (Assignment, String) -> Unit = { _, _ -> },
    onAttachmentClick: (List<DiaryAttachment>) -> Unit = {},
) {
    val subjectName = lessonSubjectName(lesson)
    val gradeAssignments = lesson.assignments.filter { it.mark != null }
    val homeworkAssignments = lesson.assignments.filter { it.isHomeworkAssignment() }
    val lessonAttachments = lessonAttachments(lesson, attachments)

    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(
                    start = 16.dp,
                    top = 12.dp,
                    end = if (gradeAssignments.isNotEmpty()) 20.dp else 16.dp,
                    bottom = 12.dp,
                ),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Top,
            ) {
                Column(
                    modifier = Modifier.width(44.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    Text(
                        text = lesson.number.toString(),
                        style =
                            MaterialTheme.typography.titleMedium.copy(
                                fontFamily = googleSansFlex(100f, 500),
                            ),
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                    )

                    if (lesson.startTime.isNotBlank()) {
                        Text(
                            text = lesson.startTime,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                        )
                    }
                }

                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        Text(
                            text = subjectName,
                            style = MaterialTheme.typography.titleMedium,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )

                        if (lesson.room.isNotBlank()) {
                            Text(
                                text = stringResource(R.string.classroom, lesson.room),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                    }

                    if (lessonAttachments.isNotEmpty()) {
                        AttachmentIconButton(
                            attachments = lessonAttachments,
                            onClick = { onAttachmentClick(lessonAttachments) },
                        )
                    }
                }
            }

            if (homeworkAssignments.isNotEmpty()) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    homeworkAssignments.forEach { assignment ->
                        AssignmentButton(
                            text = assignment.assignmentName,
                            maxLines = 1,
                            onClickLabel =
                                stringResource(
                                    R.string.open_assignment,
                                    subjectName,
                                    assignment.assignmentName.trim(),
                                ),
                            onClick = { onAssignmentClick(assignment, lesson.subjectName) },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                }
            }
        }

        if (gradeAssignments.isNotEmpty()) {
            FlowRow(
                modifier = Modifier.widthIn(max = 96.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.End),
                verticalArrangement = Arrangement.spacedBy(2.dp),
                itemVerticalAlignment = Alignment.CenterVertically,
            ) {
                gradeAssignments.forEach { assignment ->
                    MarkButton(
                        mark = assignment.mark?.mark ?: return@forEach,
                        subjectName = subjectName,
                        assignmentName = assignment.assignmentName.trim(),
                        onClick = { onAssignmentClick(assignment, lesson.subjectName) },
                    )
                }
            }
        }
    }
}

@Composable
private fun TableCell(
    text: String,
    modifier: Modifier = Modifier,
    width: Dp? = null,
    textAlign: TextAlign = TextAlign.Start,
) {
    Text(
        text = text,
        modifier =
            if (width != null) {
                modifier.width(width)
            } else {
                modifier
            },
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = textAlign,
    )
}

@Composable
private fun LessonItem(
    lesson: Lesson,
    attachments: Map<Int, List<DiaryAttachment>> = emptyMap(),
    onAssignmentClick: (Assignment, String) -> Unit = { _, _ -> },
    onAttachmentClick: (List<DiaryAttachment>) -> Unit = {},
) {
    val subjectName = lessonSubjectName(lesson)
    val gradeAssignments = lesson.assignments.filter { it.mark != null }
    val homeworkAssignments = lesson.assignments.filter { it.isHomeworkAssignment() }
    val homeworkAttachments =
        homeworkAssignments.flatMap { assignment -> attachmentsForAssignment(assignment, attachments) }
    val remainingAttachments =
        lessonAttachments(lesson, attachments).filterNot { it in homeworkAttachments }

    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(
            modifier = Modifier.width(72.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = lesson.number.toString(),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary,
            )

            Text(
                text = lesson.startTime,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }

        Column(
            modifier = Modifier.width(150.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
        ) {
            Text(
                text = subjectName,
            )

            if (lesson.room.isNotBlank()) {
                Text(
                    text = stringResource(R.string.classroom, lesson.room),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
        }

        Column(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            homeworkAssignments.forEach { assignment ->
                val assignmentAttachments = attachmentsForAssignment(assignment, attachments)

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    AssignmentButton(
                        text = assignment.assignmentName,
                        maxLines = 2,
                        onClickLabel =
                            stringResource(
                                R.string.open_assignment,
                                subjectName,
                                assignment.assignmentName.trim(),
                            ),
                        onClick = { onAssignmentClick(assignment, lesson.subjectName) },
                        modifier = Modifier.weight(1f),
                    )

                    if (assignmentAttachments.isNotEmpty()) {
                        AttachmentIconButton(
                            attachments = assignmentAttachments,
                            onClick = { onAttachmentClick(assignmentAttachments) },
                        )
                    }
                }
            }

            if (remainingAttachments.isNotEmpty()) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                ) {
                    AttachmentIconButton(
                        attachments = remainingAttachments,
                        onClick = { onAttachmentClick(remainingAttachments) },
                    )
                }
            }
        }

        FlowRow(
            modifier = Modifier.width(80.dp),
            horizontalArrangement =
                Arrangement.spacedBy(
                    space = 8.dp,
                    alignment = Alignment.CenterHorizontally,
                ),
            verticalArrangement = Arrangement.spacedBy(2.dp),
            itemVerticalAlignment = Alignment.CenterVertically,
        ) {
            gradeAssignments.forEach { assignment ->
                MarkButton(
                    mark = assignment.mark?.mark ?: return@forEach,
                    subjectName = subjectName,
                    assignmentName = assignment.assignmentName.trim(),
                    onClick = { onAssignmentClick(assignment, lesson.subjectName) },
                )
            }
        }
    }
}

@Composable
private fun MarkButton(
    mark: Int,
    subjectName: String,
    assignmentName: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val description =
        stringResource(
            R.string.grade_content_description,
            mark,
            subjectName,
            assignmentName,
        )

    Box(
        modifier =
            modifier
                .defaultMinSize(minWidth = 18.dp, minHeight = 32.dp)
                .clip(MaterialTheme.shapes.small)
                .clickable(
                    role = Role.Button,
                    onClickLabel = stringResource(R.string.open_grade),
                    onClick = onClick,
                ).semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        Text(
            text = mark.toString(),
            style =
                MaterialTheme.typography.titleLarge.copy(
                    fontFamily = googleSansFlex(100f, 500),
                ),
            color =
                if (mark == 2) {
                    MaterialTheme.colorScheme.error
                } else {
                    MaterialTheme.colorScheme.primary
                },
        )
    }
}

@Composable
private fun AssignmentButton(
    text: String,
    maxLines: Int,
    onClickLabel: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier =
            modifier
                .defaultMinSize(minHeight = 24.dp)
                .clip(MaterialTheme.shapes.small)
                .clickable(
                    role = Role.Button,
                    onClickLabel = onClickLabel,
                    onClick = onClick,
                ),
        contentAlignment = Alignment.CenterStart,
    ) {
        Text(
            text = text.trim(),
            style = MaterialTheme.typography.bodyMedium,
            maxLines = maxLines,
            overflow = TextOverflow.Ellipsis,
            softWrap = true,
        )
    }
}

@Composable
private fun lessonSubjectName(lesson: Lesson): String {
    val subjectRes = getSubjectStringRes(lesson.subjectName)

    return subjectRes?.let { stringResource(it) } ?: lesson.subjectName
}

@Composable
private fun AttachmentIconButton(
    attachments: List<DiaryAttachment>,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val description =
        stringResource(
            R.string.open_attachments,
            attachments.joinToString(", ") { attachment -> attachment.displayName() },
        )

    Box(
        modifier =
            modifier
                .size(32.dp)
                .clip(MaterialTheme.shapes.small)
                .clickable(
                    role = Role.Button,
                    onClickLabel = description,
                    onClick = onClick,
                ).semantics { contentDescription = description },
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(R.drawable.attach_file),
            contentDescription = null,
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp),
        )
    }
}

private fun lessonAttachments(
    lesson: Lesson,
    attachments: Map<Int, List<DiaryAttachment>>,
): List<DiaryAttachment> =
    lesson.assignments
        .flatMap { assignment -> attachments[assignment.id].orEmpty() }
        .distinctBy { attachment ->
            listOf(attachment.id, attachment.name, attachment.originalFileName)
        }

private fun attachmentsForAssignment(
    assignment: Assignment,
    attachments: Map<Int, List<DiaryAttachment>>,
): List<DiaryAttachment> =
    attachments[assignment.id]
        .orEmpty()
        .distinctBy { attachment ->
            listOf(attachment.id, attachment.name, attachment.originalFileName)
        }

@Composable
private fun getDayName(day: DayOfWeek): String =
    stringResource(
        when (day) {
            DayOfWeek.MONDAY -> R.string.monday
            DayOfWeek.TUESDAY -> R.string.tuesday
            DayOfWeek.WEDNESDAY -> R.string.wednesday
            DayOfWeek.THURSDAY -> R.string.thursday
            DayOfWeek.FRIDAY -> R.string.friday
            DayOfWeek.SATURDAY -> R.string.saturday
            DayOfWeek.SUNDAY -> R.string.sunday
        },
    )

@StringRes
internal fun getSubjectStringRes(subjectName: String): Int? =
    when (subjectName.trim().lowercase()) {
        "алгебра" -> {
            R.string.subject_algebra
        }

        "английский язык" -> {
            R.string.subject_english
        }

        "биология" -> {
            R.string.subject_biology
        }

        "вероятность и статистика" -> {
            R.string.subject_probability_statistics
        }

        "география" -> {
            R.string.subject_geography
        }

        "геометрия" -> {
            R.string.subject_geometry
        }

        "история" -> {
            R.string.subject_history
        }

        "информатика и икт" -> {
            R.string.subject_computer_science_short
        }

        "литература" -> {
            R.string.subject_literature
        }

        "математика" -> {
            R.string.subject_mathematics
        }

        "музыка" -> {
            R.string.subject_music
        }

        "обществознание" -> {
            R.string.subject_social_studies
        }

        "основы безопасности и защиты родины" -> {
            R.string.subject_life_safety_security_short
        }

        "русский язык" -> {
            R.string.subject_russian
        }

        "труд" -> {
            R.string.subject_labor
        }

        "физика" -> {
            R.string.subject_physics
        }

        "физкультура", "физическая культура" -> {
            R.string.subject_physical_education
        }

        "химия" -> {
            R.string.subject_chemistry
        }

        else -> {
            null
        }
    }

private fun Assignment.isHomeworkAssignment(): Boolean = typeId == AssignmentTypes.HOMEWORK && assignmentName.isNotBlank() && mark == null

private val WIDE_TABLE_MIN_WIDTH = 800.dp
