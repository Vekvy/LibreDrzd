package com.libred.data.model.diary

import kotlinx.serialization.Serializable

@Serializable
data class DiaryWeek(
    val weekStart: String,
    val weekEnd: String,
    val weekDays: List<WeekDay>,
    val laAssigns: List<kotlinx.serialization.json.JsonElement> = emptyList(),
    val termName: String,
    val className: String,
)

@Serializable
data class WeekDay(
    val date: String,
    val lessons: List<Lesson>,
)
