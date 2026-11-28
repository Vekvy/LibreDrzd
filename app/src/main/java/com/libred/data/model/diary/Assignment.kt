package com.libred.data.model.diary

import kotlinx.serialization.Serializable

@Serializable
data class Assignment(
    val id: Int,
    val typeId: Int,
    val assignmentName: String,
    val weight: Int,
    val dueDate: String,
    val classMeetingId: Int,
    val mark: AssignmentMark? = null,
)

@Serializable
data class AssignmentMark(
    val id: Int,
    val studentId: Int,
    val mark: Int,
    val resultScore: Double? = null,
    val dutyMark: Boolean,
    val assignmentId: Int,
)
