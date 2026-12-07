package com.libred.data.model.diary

import kotlinx.serialization.Serializable

@Serializable
data class Assignment(
    val id: Int,
    val assignmentName: String,
    val mark: AssignmentMark? = null,
)

@Serializable
data class AssignmentMark(
    val mark: Int,
)
