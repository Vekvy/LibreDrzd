package com.libred.ui.components

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExposedDropdownMenu
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.RadioButton
import androidx.compose.material3.SelectableDropdownMenuItem
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberSliderState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.libred.R
import com.libred.ui.theme.SettingsIconTone
import com.libred.ui.theme.googleSansFlex

enum class SettingsCardType {
    SINGLE,
    FIRST,
    MIDDLE,
    LAST,
    EXTRA_LARGE,
}

enum class SettingsSliderStyle {
    DEFAULT,
    HUE,
}

internal fun settingsCardType(
    index: Int,
    count: Int,
): SettingsCardType {
    require(count > 0)
    require(index in 0 until count)

    return when {
        count == 1 -> SettingsCardType.SINGLE
        index == 0 -> SettingsCardType.FIRST
        index == count - 1 -> SettingsCardType.LAST
        else -> SettingsCardType.MIDDLE
    }
}

@Composable
internal fun settingsCardShape(type: SettingsCardType): Shape {
    val shapes = MaterialTheme.shapes
    val outer =
        if (type == SettingsCardType.EXTRA_LARGE) {
            shapes.extraLarge
        } else {
            shapes.largeIncreased
        }
    val inner = shapes.extraSmall
    val density = LocalDensity.current

    fun androidx.compose.foundation.shape.CornerSize.toDp() =
        with(density) {
            toPx(Size.Zero, this).toDp()
        }

    val topOuter =
        type == SettingsCardType.SINGLE ||
            type == SettingsCardType.FIRST ||
            type == SettingsCardType.EXTRA_LARGE

    val bottomOuter =
        type == SettingsCardType.SINGLE ||
            type == SettingsCardType.LAST ||
            type == SettingsCardType.EXTRA_LARGE

    val topStart by animateDpAsState(
        targetValue = (if (topOuter) outer.topStart else inner.topStart).toDp(),
        animationSpec = tween(300),
        label = "cardTopStart",
    )

    val topEnd by animateDpAsState(
        targetValue = (if (topOuter) outer.topEnd else inner.topEnd).toDp(),
        animationSpec = tween(300),
        label = "cardTopEnd",
    )

    val bottomStart by animateDpAsState(
        targetValue = (if (bottomOuter) outer.bottomStart else inner.bottomStart).toDp(),
        animationSpec = tween(300),
        label = "cardBottomStart",
    )

    val bottomEnd by animateDpAsState(
        targetValue = (if (bottomOuter) outer.bottomEnd else inner.bottomEnd).toDp(),
        animationSpec = tween(300),
        label = "cardBottomEnd",
    )

    return RoundedCornerShape(
        topStart = topStart,
        topEnd = topEnd,
        bottomEnd = bottomEnd,
        bottomStart = bottomStart,
    )
}

@Composable
fun SettingsGroup(content: @Composable ColumnScope.() -> Unit) {
    Column(
        verticalArrangement = Arrangement.spacedBy(2.dp),
        content = content,
    )
}

@Composable
fun SettingsSectionHeader(
    @StringRes title: Int,
    modifier: Modifier = Modifier,
) {
    Text(
        text = stringResource(title),
        style =
            MaterialTheme.typography.titleSmall.copy(
                fontFamily = googleSansFlex(0f, 500),
            ),
        color = MaterialTheme.colorScheme.primary,
        modifier =
            modifier.padding(
                start = 8.dp,
                top = 12.dp,
                bottom = 4.dp,
            ),
    )
}

@Composable
private fun SettingsBaseCard(
    type: SettingsCardType,
    modifier: Modifier = Modifier,
    interactionModifier: Modifier = Modifier,
    contentPadding: PaddingValues = SettingsCardDefaults.ContentPadding,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
    content: @Composable BoxScope.() -> Unit,
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = settingsCardShape(type),
        colors =
            CardDefaults.cardColors(
                containerColor = containerColor,
            ),
    ) {
        Box(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .then(interactionModifier)
                    .padding(contentPadding),
            content = content,
        )
    }
}

@Composable
private fun SettingsTextCard(
    title: String,
    description: String,
    type: SettingsCardType,
    modifier: Modifier = Modifier,
    interactionModifier: Modifier = Modifier,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    titleColor: Color = Color.Unspecified,
    descriptionColor: Color = MaterialTheme.colorScheme.onSurfaceVariant,
    containerColor: Color = MaterialTheme.colorScheme.surfaceContainerHigh,
) {
    SettingsBaseCard(
        type = type,
        modifier = modifier,
        interactionModifier = interactionModifier,
        containerColor = containerColor,
    ) {
        Row(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .heightIn(min = SettingsCardDefaults.MinContentHeight),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(SettingsCardDefaults.ContentSpacing),
        ) {
            leading?.invoke()

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = titleColor,
                )

                if (description.isNotBlank()) {
                    Text(
                        text = description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = descriptionColor,
                    )
                }
            }

            trailing?.invoke()
        }
    }
}

@Composable
private fun SettingsIcon(
    @DrawableRes icon: Int,
    modifier: Modifier = Modifier,
    containerColor: Color,
    contentColor: Color,
) {
    Box(
        modifier =
            modifier
                .size(SettingsCardDefaults.IconContainerSize)
                .clip(CircleShape)
                .background(containerColor),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            tint = contentColor,
            modifier = Modifier.size(SettingsCardDefaults.IconSize),
        )
    }
}

@Composable
fun SettingsInfoCard(
    title: String,
    modifier: Modifier = Modifier,
    description: String = "",
    type: SettingsCardType = SettingsCardType.SINGLE,
    titleColor: Color = Color.Unspecified,
) {
    SettingsTextCard(
        title = title,
        description = description,
        type = type,
        modifier = modifier,
        titleColor = titleColor,
    )
}

@Composable
fun SettingsButtonCard(
    title: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    description: String = "",
    type: SettingsCardType = SettingsCardType.SINGLE,
    titleColor: Color = Color.Unspecified,
    trailing: (@Composable () -> Unit)? = null,
) {
    SettingsTextCard(
        title = title,
        description = description,
        type = type,
        modifier = modifier,
        interactionModifier = Modifier.clickable(role = Role.Button, onClick = onClick),
        trailing = trailing,
        titleColor = titleColor,
    )
}

@Composable
fun SettingsIconCard(
    @DrawableRes icon: Int,
    title: String,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    description: String = "",
    type: SettingsCardType = SettingsCardType.SINGLE,
    selected: Boolean = false,
    titleColor: Color = Color.Unspecified,
    iconTone: SettingsIconTone = SettingsIconTone.BLUE,
) {
    val resolvedTitleColor =
        when {
            titleColor != Color.Unspecified -> titleColor
            selected -> MaterialTheme.colorScheme.onSecondaryContainer
            else -> Color.Unspecified
        }
    val descriptionColor =
        if (selected) {
            MaterialTheme.colorScheme.onSecondaryContainer
        } else {
            MaterialTheme.colorScheme.onSurfaceVariant
        }
    val containerColor =
        if (selected) {
            MaterialTheme.colorScheme.secondaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceContainerHigh
        }

    SettingsTextCard(
        title = title,
        description = description,
        type = type,
        modifier = modifier,
        interactionModifier =
            if (onClick != null) {
                Modifier.clickable(role = Role.Button, onClick = onClick)
            } else {
                Modifier
            },
        leading = {
            SettingsIcon(
                icon = icon,
                containerColor = iconTone.containerColor(),
                contentColor = iconTone.contentColor,
            )
        },
        titleColor = resolvedTitleColor,
        descriptionColor = descriptionColor,
        containerColor = containerColor,
    )
}

@Composable
fun SettingsSwitchCard(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    type: SettingsCardType = SettingsCardType.SINGLE,
) {
    SettingsTextCard(
        title = title,
        description = description,
        type = type,
        modifier = modifier,
        interactionModifier =
            Modifier.toggleable(
                value = checked,
                role = Role.Switch,
                onValueChange = onCheckedChange,
            ),
        trailing = {
            Switch(
                checked = checked,
                onCheckedChange = null,
                thumbContent =
                    if (checked) {
                        {
                            Icon(
                                painter = painterResource(R.drawable.check),
                                contentDescription = null,
                                modifier = Modifier.size(SwitchDefaults.IconSize),
                            )
                        }
                    } else {
                        null
                    },
            )
        },
    )
}

@Composable
fun SettingsRadioCard(
    title: String,
    description: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    type: SettingsCardType = SettingsCardType.SINGLE,
) {
    SettingsTextCard(
        title = title,
        description = description,
        type = type,
        modifier = modifier,
        interactionModifier =
            Modifier.selectable(
                selected = selected,
                onClick = onClick,
                role = Role.RadioButton,
            ),
        leading = {
            RadioButton(
                selected = selected,
                onClick = null,
            )
        },
    )
}

@Composable
fun <T> SettingsDropdownCard(
    title: String,
    description: String,
    selected: T,
    options: List<Pair<T, String>>,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier,
    type: SettingsCardType = SettingsCardType.SINGLE,
) {
    var expanded by rememberSaveable { mutableStateOf(false) }
    val selectedLabel = options.firstOrNull { it.first == selected }?.second.orEmpty()

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it },
        modifier = modifier.fillMaxWidth(),
    ) {
        SettingsTextCard(
            title = title,
            description = description,
            type = type,
            interactionModifier =
                Modifier.menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable),
            trailing = {
                Text(
                    text = selectedLabel,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            },
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            containerColor = MenuDefaults.groupStandardContainerColor,
            shape = MenuDefaults.standaloneGroupShape,
        ) {
            options.forEachIndexed { index, (value, label) ->
                SelectableDropdownMenuItem(
                    selected = value == selected,
                    onClick = {
                        expanded = false
                        onSelect(value)
                    },
                    shapes = MenuDefaults.itemShape(index, options.size),
                    modifier = Modifier.padding(horizontal = 4.dp),
                    text = {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.bodyLarge,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis,
                        )
                    },
                    selectedLeadingIcon = {
                        Icon(
                            painter = painterResource(R.drawable.check),
                            contentDescription = null,
                            modifier = Modifier.size(MenuDefaults.LeadingIconSize),
                        )
                    },
                )
            }
        }
    }
}

@Composable
fun SettingsSliderCard(
    title: String,
    description: String,
    value: Float,
    valueText: String,
    onValueChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
    onValueChangeFinished: () -> Unit = {},
    type: SettingsCardType = SettingsCardType.SINGLE,
    valueRange: ClosedFloatingPointRange<Float> = 0f..1f,
    steps: Int = 0,
    style: SettingsSliderStyle = SettingsSliderStyle.DEFAULT,
) {
    val sliderState = rememberSliderState(value = value, trackRange = valueRange)

    LaunchedEffect(value) {
        if (sliderState.value != value) {
            sliderState.value = value
        }
    }

    val handleValueChange: (Float) -> Unit = { newValue ->
        if (sliderState.value != newValue) {
            sliderState.value = newValue
        }
        onValueChange(newValue)
    }

    SettingsBaseCard(
        type = type,
        modifier = modifier,
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                )

                Text(
                    text = valueText,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }

            if (description.isNotBlank()) {
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 2.dp),
                )
            }

            when (style) {
                SettingsSliderStyle.DEFAULT -> {
                    Slider(
                        value = value,
                        onValueChange = onValueChange,
                        onValueChangeFinished = onValueChangeFinished,
                        valueRange = valueRange,
                        steps = steps,
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .padding(top = 4.dp),
                    )
                }

                SettingsSliderStyle.HUE -> {
                    HueSlider(
                        state = sliderState,
                        value = value,
                        onValueChange = handleValueChange,
                        onValueChangeFinished = onValueChangeFinished,
                    )
                }
            }
        }
    }
}

@Composable
private fun HueSlider(
    state: androidx.compose.material3.SliderState,
    value: Float,
    onValueChange: (Float) -> Unit,
    onValueChangeFinished: () -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()

    val thumbSize by animateDpAsState(
        targetValue = if (pressed) 38.dp else 30.dp,
        animationSpec =
            spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMedium,
            ),
        label = "hueThumbSize",
    )

    val hueColor =
        remember(value) {
            Color.hsv(value.coerceIn(0f, 360f) % 360f, 0.7f, 0.95f)
        }

    val gradientColors =
        remember {
            List(13) { index ->
                Color.hsv((index * 30f) % 360f, 0.7f, 0.95f)
            }
        }

    Slider(
        state = state,
        onValueChange = onValueChange,
        onValueChangeFinished = onValueChangeFinished,
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
        interactionSource = interactionSource,
        colors = SliderDefaults.colors(thumbColor = hueColor),
        thumb = {
            Box(
                modifier =
                    Modifier
                        .size(thumbSize)
                        .shadow(5.dp, CircleShape, clip = false)
                        .background(Color.White, CircleShape)
                        .padding(4.dp)
                        .background(hueColor, CircleShape),
            )
        },
        track = {
            Canvas(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .height(16.dp),
            ) {
                drawRoundRect(
                    brush = Brush.horizontalGradient(colors = gradientColors),
                    cornerRadius =
                        CornerRadius(
                            size.height / 2f,
                            size.height / 2f,
                        ),
                )
            }
        },
    )
}

private object SettingsCardDefaults {
    val IconContainerSize = 44.dp
    val IconSize = 28.dp
    val MinContentHeight = 46.dp
    val ContentSpacing = 16.dp
    val ContentPadding = PaddingValues(horizontal = 16.dp, vertical = 16.dp)
}
