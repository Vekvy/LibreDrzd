package com.libred.ui.screens.diary

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.libred.R

@Composable
fun AttachmentPreviewDialog(
    preview: AttachmentPreviewState,
    onDismiss: () -> Unit,
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false),
    ) {
        BoxWithConstraints(
            modifier =
                Modifier
                    .fillMaxSize()
                    .padding(16.dp),
            contentAlignment = Alignment.Center,
        ) {
            val shape = MaterialTheme.shapes.extraLarge
            val dialogWidth = maxWidth.coerceAtMost(900.dp)
            val availableImageWidth = (dialogWidth - 32.dp).coerceAtLeast(1.dp)
            val availableImageHeight =
                (maxHeight - 32.dp - 64.dp - 12.dp).coerceAtLeast(120.dp)
            val imageAspect =
                preview.bitmap.width.toFloat() / preview.bitmap.height.coerceAtLeast(1)
            val imageWidth: Dp
            val imageHeight: Dp

            if (availableImageWidth / availableImageHeight > imageAspect) {
                imageHeight = availableImageHeight
                imageWidth = availableImageHeight * imageAspect
            } else {
                imageWidth = availableImageWidth
                imageHeight = availableImageWidth / imageAspect
            }

            val surfaceWidth =
                (imageWidth + 32.dp)
                    .coerceAtLeast(minOf(280.dp, dialogWidth))
                    .coerceAtMost(dialogWidth)

            Surface(
                modifier = Modifier.width(surfaceWidth),
                shape = shape,
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                tonalElevation = 6.dp,
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Text(
                            text = preview.name,
                            style = MaterialTheme.typography.titleLarge,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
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

                    Image(
                        bitmap = preview.bitmap.asImageBitmap(),
                        contentDescription = preview.name,
                        modifier =
                            Modifier
                                .size(width = imageWidth, height = imageHeight)
                                .clip(shape)
                                .background(MaterialTheme.colorScheme.surfaceContainerLowest),
                        contentScale = ContentScale.Fit,
                    )
                }
            }
        }
    }
}
