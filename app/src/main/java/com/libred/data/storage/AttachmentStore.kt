package com.libred.data.storage

import android.content.ActivityNotFoundException
import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaScannerConnection
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import com.libred.data.model.diary.DiaryAttachment
import java.io.File
import java.io.IOException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class AttachmentStore(
    context: Context,
) {
    private val context = context.applicationContext

    suspend fun saveToDownloads(
        attachment: DiaryAttachment,
        mimeType: String?,
        bytes: ByteArray,
    ): String =
        withContext(Dispatchers.IO) {
            val fileName = attachment.safeFileName()

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                saveToMediaStore(fileName, mimeType, bytes)
            } else {
                saveToLegacyDownloads(fileName, mimeType, bytes)
            }

            "${Environment.DIRECTORY_DOWNLOADS}/LibreDrzd/$fileName"
        }

    suspend fun savePreview(
        attachment: DiaryAttachment,
        bytes: ByteArray,
    ): File =
        withContext(Dispatchers.IO) {
            val directory =
                File(context.cacheDir, "attachments/${attachment.id}").apply {
                    if (!exists()) {
                        mkdirs()
                    }
                }
            directory.listFiles()?.forEach { it.delete() }

            File(directory, attachment.safeFileName()).also { file ->
                file.outputStream().use { it.write(bytes) }
            }
        }

    fun decodePreviewBitmap(
        file: File,
        maxDimension: Int = MAX_PREVIEW_DIMENSION,
    ): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeFile(file.absolutePath, bounds)
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) {
            return null
        }

        var sampleSize = 1
        while (bounds.outWidth / sampleSize > maxDimension ||
            bounds.outHeight / sampleSize > maxDimension
        ) {
            sampleSize *= 2
        }

        val options = BitmapFactory.Options().apply { inSampleSize = sampleSize }
        return BitmapFactory.decodeFile(file.absolutePath, options)
    }

    fun openExternally(
        file: File,
        mimeType: String?,
    ): Boolean {
        val uri =
            FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                file,
            )
        val intent =
            Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uri, mimeType?.takeIf { it.isNotBlank() } ?: "*/*")
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
            }

        return try {
            context.startActivity(intent)
            true
        } catch (_: ActivityNotFoundException) {
            false
        } catch (_: SecurityException) {
            false
        }
    }

    private fun saveToMediaStore(
        fileName: String,
        mimeType: String?,
        bytes: ByteArray,
    ) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            return
        }

        val resolver = context.contentResolver
        val values =
            ContentValues().apply {
                put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                put(MediaStore.Downloads.MIME_TYPE, mimeType ?: "application/octet-stream")
                put(
                    MediaStore.Downloads.RELATIVE_PATH,
                    "${Environment.DIRECTORY_DOWNLOADS}/LibreDrzd",
                )
                put(MediaStore.Downloads.IS_PENDING, 1)
            }
        val uri =
            resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                ?: throw IOException("Could not create download entry")

        try {
            resolver.openOutputStream(uri)?.use { output ->
                output.write(bytes)
            } ?: throw IOException("Could not open download output stream")

            values.clear()
            values.put(MediaStore.Downloads.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
        } catch (e: Exception) {
            resolver.delete(uri, null, null)
            throw e
        }
    }

    @Suppress("DEPRECATION")
    private fun saveToLegacyDownloads(
        fileName: String,
        mimeType: String?,
        bytes: ByteArray,
    ) {
        val directory =
            File(
                Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS),
                "LibreDrzd",
            )
        if (!directory.exists() && !directory.mkdirs()) {
            throw IOException("Could not create downloads directory")
        }

        val target = uniqueFile(directory, fileName)
        target.outputStream().use { it.write(bytes) }

        MediaScannerConnection.scanFile(
            context,
            arrayOf(target.absolutePath),
            arrayOf(mimeType ?: "application/octet-stream"),
            null,
        )
    }

    private fun uniqueFile(
        directory: File,
        fileName: String,
    ): File {
        var candidate = File(directory, fileName)
        if (!candidate.exists()) {
            return candidate
        }

        val dotIndex = fileName.lastIndexOf('.')
        val baseName = if (dotIndex > 0) fileName.substring(0, dotIndex) else fileName
        val extension = if (dotIndex > 0) fileName.substring(dotIndex) else ""
        var counter = 1

        while (candidate.exists()) {
            candidate = File(directory, "$baseName ($counter)$extension")
            counter++
        }

        return candidate
    }

    private companion object {
        const val MAX_PREVIEW_DIMENSION = 2048
    }
}
