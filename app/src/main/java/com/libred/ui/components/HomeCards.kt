
package com.libred.ui.components

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CornerBasedShape
import androidx.compose.foundation.shape.CornerSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.libred.R

private fun CornerBasedShape.inset(
    size: Size,
    density: Density,
    inset: Dp,
    minRadius: Dp = 4.dp,
): RoundedCornerShape {
    val insetPx = with(density) { inset.toPx() }
    val minRadiusPx = with(density) { minRadius.toPx() }

    fun CornerSize.insetCorner(): CornerSize {
        val radiusPx = toPx(size, density)

        val adjustedRadius =
            (radiusPx - insetPx)
                .coerceAtLeast(minRadiusPx)

        return with(density) {
            CornerSize(adjustedRadius.toDp())
        }
    }

    return RoundedCornerShape(
        topStart = topStart.insetCorner(),
        topEnd = topEnd.insetCorner(),
        bottomEnd = bottomEnd.insetCorner(),
        bottomStart = bottomStart.insetCorner(),
    )
}

@Composable
fun HomeCard(
    modifier: Modifier = Modifier,
    @DrawableRes icon: Int,
    @StringRes title: Int,
    @StringRes description: Int? = null,
    @StringRes actionDescription: Int,
    badgeCount: Int = 0,
    enabled: Boolean = true,
    onClick: () -> Unit,
) {
    val topHeight = 120.dp
    val topInset = 8.dp

    val bottomHeight = 56.dp
    val bottomStartPadding = 14.dp
    val bottomEndPadding = 8.dp

    val cardSpacing = 2.dp

    val iconSize = 64.dp
    val textSpacing = 2.dp

    val shapes = MaterialTheme.shapes
    val density = LocalDensity.current

    BoxWithConstraints(
        modifier = modifier.fillMaxWidth(),
    ) {
        val topSize =
            with(density) {
                Size(
                    width = maxWidth.toPx(),
                    height = topHeight.toPx(),
                )
            }

        val topShape =
            shapes.extraLargeIncreased.copy(
                bottomStart = shapes.extraSmall.bottomStart,
                bottomEnd = shapes.extraSmall.bottomEnd,
            )

        val innerTopShape =
            topShape.inset(
                size = topSize,
                density = density,
                inset = topInset,
            )

        val bottomShape =
            shapes.extraSmall.copy(
                bottomStart = shapes.largeIncreased.bottomStart,
                bottomEnd = shapes.largeIncreased.bottomEnd,
            )

        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .alpha(if (enabled) 1f else 0.45f),
            verticalArrangement = Arrangement.spacedBy(cardSpacing),
        ) {
            Box(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(topHeight)
                        .clip(topShape)
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                        .clickable(enabled = enabled, onClick = onClick),
            ) {
                Box(
                    modifier =
                        Modifier
                            .fillMaxSize()
                            .padding(topInset)
                            .clip(innerTopShape)
                            .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center,
                ) {
                    BadgedBox(
                        badge = {
                            if (badgeCount > 0) {
                                Badge(
                                    modifier = Modifier.size(20.dp),
                                ) {
                                    Text(
                                        text = badgeCount.toString(),
                                        style = MaterialTheme.typography.bodyMedium,
                                    )
                                }
                            }
                        },
                    ) {
                        Icon(
                            painter = painterResource(icon),
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onPrimaryContainer,
                            modifier = Modifier.size(iconSize),
                        )
                    }
                }
            }

            Row(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(bottomHeight)
                        .clip(bottomShape)
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                        .clickable(enabled = enabled, onClick = onClick)
                        .padding(
                            start = bottomStartPadding,
                            end = bottomEndPadding,
                        ),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(textSpacing),
                ) {
                    Text(
                        text = stringResource(title),
                        color = MaterialTheme.colorScheme.onSurface,
                        style = MaterialTheme.typography.titleMedium,
                    )

                    if (description != null) {
                        Text(
                            text = stringResource(description),
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }

                FilledIconButton(
                    onClick = onClick,
                    enabled = enabled,
                ) {
                    Icon(
                        painter = painterResource(R.drawable.arrow_forward_rtl),
                        contentDescription = stringResource(actionDescription),
                    )
                }
            }
        }
    }
}
