package com.libred.data.model.diary

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Lesson(
    val isEaLesson: Boolean,
    @SerialName("classmeetingId")
    val classMeetingId: Int,
    val day: String,
    val number: Int,
    val relay: Int,
    val room: String,
    val startTime: String,
    val endTime: String,
    val subjectName: String,
    val assignments: List<Assignment> = emptyList(),
)
