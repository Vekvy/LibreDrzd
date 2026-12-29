package com.libred.data.model.diary

import kotlinx.serialization.Serializable

@Serializable
data class Assignment(
    val id: Int,
    val typeId: Int = 0,
    val assignmentName: String,
    val dueDate: String? = null,
    val mark: AssignmentMark? = null,
)

@Serializable
data class AssignmentMark(
    val mark: Int,
)
