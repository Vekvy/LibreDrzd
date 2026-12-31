package com.libred.ui.screens.diary

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.libred.R
import com.libred.data.model.diary.DiaryAttachment
import com.libred.data.storage.displayName
import com.libred.data.storage.isPreviewableAttachment
import com.libred.data.storage.mimeType
import com.libred.ui.message

@Composable
fun AttachmentInfoDialog(
    state: AttachmentDialogState,
    onDismiss: () -> Unit,
    onDownload: (DiaryAttachment) -> Unit,
    onPreview: (DiaryAttachment) -> Unit,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        Surface(
            modifier =
                Modifier
                    .padding(horizontal = 24.dp)
                    .widthIn(max = 560.dp)
                    .fillMaxWidth(),
            shape = MaterialTheme.shapes.extraLarge,
            color = MaterialTheme.colorScheme.surfaceContainerHigh,
            tonalElevation = 6.dp,
        ) {
            Column(
                modifier =
                    Modifier
                        .verticalScroll(rememberScrollState())
                        .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(
                        text = stringResource(R.string.attachment_info),
                        style = MaterialTheme.typography.headlineSmall,
                        modifier = Modifier.weight(1f),
                    )

                    FilledIconButton(
                        onClick = onDismiss,
                        colors =
                            IconButtonDefaults.filledIconButtonColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            ),
                    ) {
                        Icon(
                            painter = painterResource(R.drawable.close),
                            contentDescription = stringResource(R.string.close),
                        )
                    }
                }

                state.attachments.forEachIndexed { index, attachment ->
                    if (index > 0) {
                        HorizontalDivider(
                            color = MaterialTheme.colorScheme.outlineVariant,
                        )
                    }

                    AttachmentDetails(
                        attachment = attachment,
                        isBusy = state.activeAttachmentId != null,
                        activeAction =
                            if (state.activeAttachmentId == attachment.id) {
                                state.activeAction
                            } else {
                                null
                            },
                        onDownload = { onDownload(attachment) },
                        onPreview = { onPreview(attachment) },
                    )
                }

                (state.notice as? AttachmentNotice.Error)?.let { notice ->
                    Text(
                        text = notice.error.message(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.error,
                    )
                }
            }
        }
    }
}

@Composable
private fun AttachmentDetails(
    attachment: DiaryAttachment,
    isBusy: Boolean,
    activeAction: AttachmentAction?,
    onDownload: () -> Unit,
    onPreview: () -> Unit,
) {
    val name = attachment.displayName()
    val originalFileName = attachment.originalFileName?.trim()
    val description = attachment.description?.trim()
    val mimeType = attachment.mimeType()

    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        AttachmentField(
            label = stringResource(R.string.attachment_name),
            value = name,
        )

        if (!originalFileName.isNullOrBlank()) {
            AttachmentField(
                label = stringResource(R.string.attachment_original_name),
                value = originalFileName,
            )
        }

        if (!description.isNullOrBlank()) {
            AttachmentField(
                label = stringResource(R.string.attachment_description),
                value = description,
            )
        }

        if (attachment.id > 0) {
            AttachmentField(
                label = stringResource(R.string.attachment_id),
                value = attachment.id.toString(),
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.End),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            if (isPreviewableAttachment(mimeType)) {
                OutlinedButton(
                    onClick = onPreview,
                    enabled = !isBusy,
                ) {
                    if (activeAction == AttachmentAction.PREVIEW) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp,
                            color = LocalContentColor.current,
                        )
                    } else {
                        Text(stringResource(R.string.attachment_preview))
                    }
                }
            }

            Button(
                onClick = onDownload,
                enabled = !isBusy,
            ) {
                if (activeAction == AttachmentAction.DOWNLOAD) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = LocalContentColor.current,
                    )
                } else {
                    Text(stringResource(R.string.attachment_download))
                }
            }
        }
    }
}

@Composable
private fun AttachmentField(
    label: String,
    value: String,
) {
    val fieldState = remember(value) { TextFieldState(value) }

    OutlinedTextField(
        state = fieldState,
        modifier = Modifier.fillMaxWidth(),
        label = {
            Text(label)
        },
        readOnly = true,
        lineLimits = TextFieldLineLimits.MultiLine(),
        shape = MaterialTheme.shapes.large,
    )
}
