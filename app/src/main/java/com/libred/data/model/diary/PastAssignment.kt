package com.libred.data.model.diary

import kotlinx.serialization.Serializable

@Serializable
data class PastAssignment(
    val assignmentName: String,
    val dueDate: String? = null,
    val subjectName: String,
)
