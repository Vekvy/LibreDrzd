package com.libred.ui.components

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material3.Badge
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.libred.R
import com.libred.data.model.diary.DiaryAttachment
import com.libred.data.model.diary.Lesson
import com.libred.data.model.diary.WeekDay
import com.libred.ui.theme.googleSansFlex
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.format.DateTimeFormatter

@Composable
fun DaySection(
    day: WeekDay,
    attachments: Map<Int, List<DiaryAttachment>> = emptyMap(),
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
                val tableWidth = maxOf(maxWidth, 800.dp)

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
) {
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
            val subjectRes = getSubjectStringRes(lesson.subjectName)

            Text(
                text =
                    subjectRes?.let { stringResource(it) }
                        ?: lesson.subjectName,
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
            lesson.assignments
                .filter { it.mark == null && it.assignmentName.isNotBlank() }
                .forEach { assignment ->
                    AssignmentText(text = assignment.assignmentName)
                }

            val attachmentNames =
                lesson.assignments
                    .flatMap { assignment -> attachments[assignment.id].orEmpty() }
                    .map { attachment -> attachment.originalFileName ?: attachment.name }
                    .filter { name -> name.isNotBlank() }
                    .distinct()

            if (attachmentNames.isNotEmpty()) {
                Text(
                    text = stringResource(R.string.attachment, attachmentNames.joinToString()),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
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
            lesson.assignments
                .mapNotNull { it.mark?.mark }
                .forEach { mark ->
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
    }
}

@Composable
private fun AssignmentText(
    text: String,
    modifier: Modifier = Modifier,
) {
    Text(
        text = text.trim(),
        modifier = modifier,
        style = MaterialTheme.typography.bodyMedium,
        maxLines = 2,
        overflow = TextOverflow.Ellipsis,
    )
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
private fun getSubjectStringRes(subjectName: String): Int? =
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
