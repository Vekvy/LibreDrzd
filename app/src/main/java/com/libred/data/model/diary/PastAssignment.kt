package com.libred.data.model.diary

import kotlinx.serialization.Serializable

@Serializable
data class PastAssignment(
    val id: Int = 0,
    val typeId: Int = 0,
    val assignmentName: String,
    val dueDate: String? = null,
    val subjectName: String,
)
