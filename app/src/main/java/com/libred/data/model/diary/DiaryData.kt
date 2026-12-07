package com.libred.data.model.diary

data class DiaryData(
    val week: DiaryWeek,
    val pastMandatory: List<PastAssignment>,
    val attachments: Map<Int, List<DiaryAttachment>>,
)
