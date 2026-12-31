package com.libred.data.storage

import android.webkit.MimeTypeMap
import com.libred.data.model.diary.DiaryAttachment

private val INVALID_FILE_NAME_CHARS = Regex("""[\u0000-\u001F\\/:*?"<>|]""")

private val EXTERNAL_PREVIEW_MIME_TYPES =
    setOf(
        "application/pdf",
        "application/msword",
        "application/vnd.ms-excel",
        "application/vnd.ms-powerpoint",
        "application/vnd.openxmlformats-officedocument.wordprocessingml.document",
        "application/vnd.openxmlformats-officedocument.spreadsheetml.sheet",
        "application/vnd.openxmlformats-officedocument.presentationml.presentation",
        "application/rtf",
    )

fun DiaryAttachment.displayName(): String =
    originalFileName?.trim()?.takeIf { it.isNotBlank() }
        ?: name.trim().takeIf { it.isNotBlank() }
        ?: "attachment-${id}"

fun DiaryAttachment.safeFileName(): String {
    val raw = displayName()

    val cleaned =
        raw
            .substringAfterLast('/')
            .substringAfterLast('\\')
            .replace(INVALID_FILE_NAME_CHARS, "_")
            .trim()
            .trim('.', ' ')

    return cleaned.ifBlank { "attachment-${id}" }
}

fun DiaryAttachment.mimeType(): String? {
    val extension = safeFileName().substringAfterLast('.', "").lowercase()

    return if (extension.isBlank()) {
        null
    } else {
        MimeTypeMap.getSingleton().getMimeTypeFromExtension(extension)
    }
}

fun isPreviewableAttachment(mimeType: String?): Boolean {
    if (mimeType.isNullOrBlank()) {
        return false
    }

    return mimeType.startsWith("image/") ||
        mimeType.startsWith("text/") ||
        mimeType.startsWith("audio/") ||
        mimeType.startsWith("video/") ||
        mimeType in EXTERNAL_PREVIEW_MIME_TYPES
}
