package com.libred.data.model.diary

import kotlinx.serialization.Serializable

@Serializable
data class AssignmentInfo(
    val id: Int = 0,
    val assignmentName: String = "",
    val activityName: String? = null,
    val problemName: String? = null,
    val subjectGroup: AssignmentSubjectGroup? = null,
    val teachers: List<AssignmentTeacher> = emptyList(),
    val weight: Int? = null,
    val date: String = "",
    val description: String? = null,
    val attachments: List<DiaryAttachment> = emptyList(),
)

@Serializable
data class AssignmentSubjectGroup(
    val id: Int = 0,
    val name: String = "",
)

@Serializable
data class AssignmentTeacher(
    val id: Int = 0,
    val name: String = "",
)
