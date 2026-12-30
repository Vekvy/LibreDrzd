package com.libred.ui.components

import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.libred.R

@Composable
fun AppTopBar(
    title: @Composable () -> Unit,
    modifier: Modifier = Modifier,
    subtitle: (@Composable () -> Unit)? = null,
    onBackClick: (() -> Unit)? = null,
    actions: @Composable RowScope.() -> Unit = {},
) {
    if (subtitle != null) {
        TopAppBar(
            title = title,
            subtitle = subtitle,
            modifier = modifier,
            navigationIcon = {
                BackNavigationIcon(onBackClick)
            },
            actions = actions,
        )
    } else {
        TopAppBar(
            title = title,
            modifier = modifier,
            navigationIcon = {
                BackNavigationIcon(onBackClick)
            },
            actions = actions,
        )
    }
}

@Composable
private fun BackNavigationIcon(onBackClick: (() -> Unit)?) {
    if (onBackClick == null) return

    FilledIconButton(
        onClick = onBackClick,
        modifier = Modifier.padding(start = 12.dp),
        colors =
            IconButtonDefaults.filledIconButtonColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            ),
    ) {
        Icon(
            painter = painterResource(R.drawable.arrow_back_rtl),
            contentDescription = stringResource(R.string.back),
        )
    }
}
