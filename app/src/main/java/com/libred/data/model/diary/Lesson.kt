package com.libred.data.model.diary

import kotlinx.serialization.Serializable

@Serializable
data class Lesson(
    val number: Int = 0,
    val room: String = "",
    val startTime: String = "",
    val subjectName: String = "",
    val assignments: List<Assignment> = emptyList(),
)
