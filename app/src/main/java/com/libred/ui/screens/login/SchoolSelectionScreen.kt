package com.libred.ui.screens.login

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.ExposedDropdownMenu
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SelectableDropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.libred.R
import com.libred.data.error.AppError
import com.libred.data.model.school.SchoolLevel
import com.libred.data.model.school.SchoolOption
import com.libred.ui.components.LoadErrorState
import com.libred.ui.message

@Composable
fun SchoolSelectionScreen(
    state: LoginUiState,
    onSchoolExpandedChange: (SchoolLevel, Boolean) -> Unit,
    onSchoolSelected: (SchoolLevel, Int) -> Unit,
    onRetrySchool: () -> Unit,
    onContinueClick: () -> Unit,
    onSettingsClick: () -> Unit,
) {
    Scaffold { innerPadding ->
        Box(Modifier.fillMaxSize()) {
            BoxWithConstraints(
                modifier =
                    Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .consumeWindowInsets(innerPadding)
                        .imePadding(),
            ) {
                val wide = maxWidth >= 840.dp

                Column(modifier = Modifier.fillMaxSize()) {
                    Box(
                        modifier =
                            Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                    ) {
                        if (wide) {
                            WideSchoolContent(
                                state = state,
                                onSchoolExpandedChange = onSchoolExpandedChange,
                                onSchoolSelected = onSchoolSelected,
                                onRetrySchool = onRetrySchool,
                            )
                        } else {
                            CompactSchoolContent(
                                state = state,
                                onSchoolExpandedChange = onSchoolExpandedChange,
                                onSchoolSelected = onSchoolSelected,
                                onRetrySchool = onRetrySchool,
                            )
                        }
                    }

                    Box(
                        modifier =
                            Modifier
                                .fillMaxWidth()
                                .padding(vertical = 16.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            modifier =
                                Modifier
                                    .widthIn(max = 1200.dp)
                                    .fillMaxWidth()
                                    .padding(horizontal = if (wide) 32.dp else 24.dp),
                            contentAlignment = if (wide) Alignment.CenterEnd else Alignment.Center,
                        ) {
                            ContinueButton(
                                enabled = state.canContinue,
                                onClick = onContinueClick,
                                modifier =
                                    Modifier
                                        .widthIn(max = if (wide) 460.dp else 500.dp)
                                        .fillMaxWidth(),
                            )
                        }
                    }
                }
            }

            FilledIconButton(
                onClick = onSettingsClick,
                modifier =
                    Modifier
                        .align(Alignment.TopEnd)
                        .padding(
                            top = innerPadding.calculateTopPadding() + 12.dp,
                            end = 16.dp,
                        ),
                colors =
                    IconButtonDefaults.filledIconButtonColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    ),
            ) {
                Icon(
                    painter = painterResource(R.drawable.settings_fill),
                    contentDescription = stringResource(R.string.settings),
                )
            }

            AnimatedVisibility(
                visible = state.isRestoring || state.isSchoolLoading || state.isSchoolBusy,
                modifier =
                    Modifier
                        .align(Alignment.TopCenter)
                        .padding(top = innerPadding.calculateTopPadding()),
                enter = fadeIn(tween(300)),
                exit = fadeOut(tween(300)),
            ) {
                LinearProgressIndicator(
                    modifier =
                        Modifier
                            .fillMaxWidth()
                            .height(6.dp),
                )
            }
        }
    }
}

@Composable
private fun CompactSchoolContent(
    state: LoginUiState,
    onSchoolExpandedChange: (SchoolLevel, Boolean) -> Unit,
    onSchoolSelected: (SchoolLevel, Int) -> Unit,
    onRetrySchool: () -> Unit,
) {
    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(24.dp),
    ) {
        SchoolHeader()

        SchoolFields(
            state = state,
            onSchoolExpandedChange = onSchoolExpandedChange,
            onSchoolSelected = onSchoolSelected,
            onRetrySchool = onRetrySchool,
            modifier =
                Modifier
                    .widthIn(max = 420.dp)
                    .fillMaxWidth()
                    .align(Alignment.CenterHorizontally),
        )
    }
}

@Composable
private fun WideSchoolContent(
    state: LoginUiState,
    onSchoolExpandedChange: (SchoolLevel, Boolean) -> Unit,
    onSchoolSelected: (SchoolLevel, Int) -> Unit,
    onRetrySchool: () -> Unit,
) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            modifier =
                Modifier
                    .widthIn(max = 1200.dp)
                    .fillMaxWidth()
                    .padding(horizontal = 32.dp, vertical = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(48.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                SchoolHeader(wide = true)
            }

            Card(
                modifier =
                    Modifier
                        .widthIn(max = 460.dp)
                        .fillMaxWidth(),
                shape = MaterialTheme.shapes.extraLarge,
                colors =
                    CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                    ),
            ) {
                Column(
                    modifier =
                        Modifier
                            .verticalScroll(rememberScrollState())
                            .padding(28.dp),
                    verticalArrangement = Arrangement.spacedBy(20.dp),
                ) {
                    SchoolFields(
                        state = state,
                        onSchoolExpandedChange = onSchoolExpandedChange,
                        onSchoolSelected = onSchoolSelected,
                        onRetrySchool = onRetrySchool,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        }
    }
}

@Composable
private fun SchoolHeader(wide: Boolean = false) {
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Text(
            text = stringResource(R.string.app_name),
            style =
                if (wide) {
                    MaterialTheme.typography.displayMedium
                } else {
                    MaterialTheme.typography.displaySmall
                },
        )

        Text(
            text = stringResource(R.string.school_selection_title),
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
    }
}

@Composable
private fun SchoolFields(
    state: LoginUiState,
    onSchoolExpandedChange: (SchoolLevel, Boolean) -> Unit,
    onSchoolSelected: (SchoolLevel, Int) -> Unit,
    onRetrySchool: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val hasLoadedOptions = state.schoolOptions.values.any { it.isNotEmpty() }
    val schoolError = state.schoolError

    if (schoolError != null && !hasLoadedOptions) {
        LoadErrorState(
            title = stringResource(R.string.error_school_load_failed),
            message =
                schoolError
                    .takeUnless { it == AppError.SCHOOL_LOAD_FAILED }
                    ?.message(),
            onRetry = onRetrySchool,
            modifier =
                modifier.padding(
                    top = 16.dp,
                    bottom = 8.dp,
                ),
        )
        return
    }

    if (!hasLoadedOptions && (state.isRestoring || state.isSchoolLoading)) {
        Text(
            text = stringResource(R.string.school_loading),
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center,
            modifier =
                modifier
                    .fillMaxWidth()
                    .padding(
                        top = 32.dp,
                        bottom = 32.dp,
                    ),
        )
        return
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        SchoolLevel.entries.forEachIndexed { index, level ->
            val previous = SchoolLevel.entries.getOrNull(index - 1)
            val parentSelected = previous == null || state.schoolSelected[previous] != null
            val options = state.schoolOptions[level].orEmpty()
            val enabled =
                parentSelected &&
                    options.isNotEmpty() &&
                    !state.isRestoring &&
                    !state.isLoading &&
                    !state.isSchoolLoading &&
                    !state.isSchoolBusy &&
                    state.schoolError == null

            SchoolDropdown(
                level = level,
                options = options,
                selectedId = state.schoolSelected[level],
                expanded = state.expandedLevel == level,
                enabled = enabled,
                onExpandedChange = { expanded ->
                    onSchoolExpandedChange(level, expanded)
                },
                onSelect = { optionId ->
                    onSchoolSelected(level, optionId)
                },
            )
        }

        if (state.isRestoring || state.isSchoolLoading || state.isSchoolBusy) {
            Text(
                text =
                    stringResource(
                        if (state.isRestoring || state.isSchoolLoading) {
                            R.string.school_loading
                        } else {
                            R.string.school_updating
                        },
                    ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 4.dp),
            )
        }

        if (schoolError != null) {
            LoadErrorState(
                title = stringResource(R.string.error_school_options_load_failed),
                message =
                    schoolError
                        .takeUnless { it == AppError.SCHOOL_OPTIONS_LOAD_FAILED }
                        ?.message(),
                onRetry = onRetrySchool,
                modifier = Modifier.padding(top = 8.dp),
            )
        }
    }
}

@Composable
private fun SchoolDropdown(
    level: SchoolLevel,
    options: List<SchoolOption>,
    selectedId: Int?,
    expanded: Boolean,
    enabled: Boolean,
    onExpandedChange: (Boolean) -> Unit,
    onSelect: (Int) -> Unit,
) {
    val selectedName =
        options.firstOrNull { it.id == selectedId }?.localizedName()
            ?: stringResource(R.string.school_select_placeholder)
    val menuExpanded = expanded && enabled && options.isNotEmpty()
    val fieldState = remember(selectedName) { TextFieldState(selectedName) }

    ExposedDropdownMenuBox(
        expanded = menuExpanded,
        onExpandedChange = { next ->
            if (enabled && options.isNotEmpty()) {
                onExpandedChange(next)
            }
        },
        modifier = Modifier.fillMaxWidth(),
    ) {
        OutlinedTextField(
            state = fieldState,
            readOnly = true,
            enabled = enabled,
            lineLimits = TextFieldLineLimits.SingleLine,
            label = { Text(stringResource(level.labelRes)) },
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(expanded = menuExpanded)
            },
            shape = MaterialTheme.shapes.large,
            modifier =
                Modifier
                    .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
                    .fillMaxWidth(),
        )

        ExposedDropdownMenu(
            expanded = menuExpanded,
            onDismissRequest = { onExpandedChange(false) },
            containerColor = MenuDefaults.groupStandardContainerColor,
            shape = MenuDefaults.standaloneGroupShape,
        ) {
            val optionCount = options.size

            options.forEachIndexed { index, option ->
                SelectableDropdownMenuItem(
                    selected = option.id == selectedId,
                    onClick = { onSelect(option.id) },
                    shapes = MenuDefaults.itemShape(index, optionCount),
                    modifier = Modifier.padding(horizontal = 4.dp),
                    text = {
                        Text(
                            text = option.localizedName(),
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
private fun ContinueButton(
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier.height(64.dp),
    ) {
        Icon(
            painter = painterResource(R.drawable.arrow_forward_rtl),
            contentDescription = stringResource(R.string.continue_action),
            modifier = Modifier.size(28.dp),
        )
    }
}
