package com.libred.data.model.diary

import kotlinx.serialization.Serializable

@Serializable
data class DiaryInit(
    val students: List<DiaryStudent> = emptyList(),
    val currentStudentId: Int = 0,
    val weekStart: String,
    val withLaAssigns: Boolean = true,
)

@Serializable
data class DiaryStudent(
    val studentId: Int,
    val nickName: String = "",
)
