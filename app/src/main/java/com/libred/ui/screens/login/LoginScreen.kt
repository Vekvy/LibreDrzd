package com.libred.ui.screens.login

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedSecureTextField
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.libred.R

@Composable
fun LoginScreen(
    state: LoginUiState,
    onLoginClick: () -> Unit,
) {
    Scaffold { innerPadding ->
        AnimatedVisibility(
            visible = state.isLoading,
            enter = fadeIn(animationSpec = tween(300)),
            exit = fadeOut(animationSpec = tween(300)),
        ) {
            LinearProgressIndicator(
                modifier =
                    Modifier
                        .padding(top = innerPadding.calculateTopPadding())
                        .fillMaxWidth()
                        .height(6.dp),
            )
        }

        Column(
            modifier =
                Modifier
                    .padding(innerPadding)
                    .padding(horizontal = 24.dp)
                    .imePadding(),
        ) {
            Text(
                text = stringResource(R.string.app_name),
                style = MaterialTheme.typography.displayMedium,
                modifier = Modifier.padding(top = 8.dp),
            )
            Text(
                text = stringResource(R.string.enter_your_credentials),
                style = MaterialTheme.typography.titleLarge,
            )

            Spacer(Modifier.weight(1f))

            Column(
                modifier =
                    Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 32.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                OutlinedTextField(
                    state = state.username,
                    label = { Text(stringResource(R.string.username)) },
                    lineLimits = TextFieldLineLimits.SingleLine,
                    enabled = !state.isLoading,
                    shape = MaterialTheme.shapes.large,
                    modifier =
                        Modifier
                            .height(64.dp)
                            .widthIn(max = 350.dp)
                            .fillMaxWidth(),
                )
                OutlinedSecureTextField(
                    state = state.password,
                    label = { Text(stringResource(R.string.password)) },
                    enabled = !state.isLoading,
                    shape = MaterialTheme.shapes.large,
                    modifier =
                        Modifier
                            .height(64.dp)
                            .widthIn(max = 350.dp)
                            .fillMaxWidth(),
                )
            }

            Spacer(Modifier.weight(1f))

            Button(
                onClick = onLoginClick,
                enabled = state.canLogin,
                modifier =
                    Modifier
                        .align(Alignment.End)
                        .widthIn(max = 500.dp)
                        .fillMaxWidth()
                        .height(72.dp),
            ) {
                Icon(
                    painter = painterResource(R.drawable.arrow_forward_rtl),
                    contentDescription = stringResource(R.string.login_action),
                    modifier = Modifier.size(28.dp),
                )
            }
        }
    }
}
