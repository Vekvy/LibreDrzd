package com.libred.data.model.diary

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class DiaryAttachment(
    val id: Int = 0,
    val name: String = "",
    val originalFileName: String? = null,
    val description: String? = null,
)

@Serializable
data class DiaryAttachmentGroup(
    val assignmentId: Int,
    val attachments: List<DiaryAttachment> = emptyList(),
    val answerFiles: List<DiaryAttachment> = emptyList(),
)

@Serializable
data class DiaryAttachmentsRequest(
    @SerialName("assignId")
    val assignmentIds: List<Int>,
)
