package com.travelmate.ui.screens.auth

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.travelmate.R
import com.travelmate.core.asString
import com.travelmate.core.uiText
import com.travelmate.ui.components.EmptyState
import com.travelmate.ui.components.GlassCard
import com.travelmate.ui.components.TMPrimaryButton
import com.travelmate.ui.components.TMTextField
import com.travelmate.ui.components.TMTopBar
import com.travelmate.ui.components.readableWidth
import com.travelmate.ui.theme.AmbientBackground
import com.travelmate.ui.theme.Spacing
import com.travelmate.ui.theme.ThemePreviews
import com.travelmate.ui.theme.TravelMateTheme

/** Route: forgot_password. Sends a Firebase password reset link to the email the user enters. */
@Composable
fun ForgotPasswordRoute(
    onBack: () -> Unit,
    viewModel: ForgotPasswordViewModel = viewModel(factory = ForgotPasswordViewModel.Factory),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    ForgotPasswordScreen(state = state, onEvent = viewModel::onEvent, onBack = onBack)
}

@Composable
fun ForgotPasswordScreen(
    state: ForgotPasswordUiState,
    onEvent: (ForgotPasswordEvent) -> Unit,
    onBack: () -> Unit,
) {
    val colors = TravelMateTheme.colors
    AmbientBackground {
        Column(Modifier.fillMaxSize()) {
            TMTopBar(title = stringResource(R.string.forgot_title), onBack = onBack)
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .readableWidth()
                    .imePadding()
                    .navigationBarsPadding()
                    .padding(horizontal = Spacing.gutter, vertical = Spacing.lg),
                verticalArrangement = Arrangement.spacedBy(Spacing.lg),
            ) {
                if (state.sent) {
                    GlassCard(Modifier.fillMaxWidth()) {
                        EmptyState(
                            icon = Icons.Rounded.Email,
                            title = stringResource(R.string.forgot_sent_title),
                            message = stringResource(R.string.forgot_sent_message, state.email.trim()),
                        )
                    }
                    TMPrimaryButton(text = stringResource(R.string.forgot_back_to_login), onClick = onBack)
                    TextButton(
                        onClick = { onEvent(ForgotPasswordEvent.UseAnotherEmail) },
                        modifier = Modifier.align(Alignment.CenterHorizontally),
                    ) {
                        Text(stringResource(R.string.forgot_other_email), color = colors.secondary)
                    }
                } else {
                    Text(
                        stringResource(R.string.forgot_intro),
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary,
                        textAlign = TextAlign.Start,
                    )
                    TMTextField(
                        value = state.email,
                        onValueChange = { onEvent(ForgotPasswordEvent.EmailChanged(it)) },
                        label = stringResource(R.string.label_email),
                        leadingIcon = Icons.Rounded.Email,
                        error = state.error?.asString(),
                        enabled = !state.loading,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { onEvent(ForgotPasswordEvent.Submit) }),
                    )
                    TMPrimaryButton(
                        text = stringResource(R.string.forgot_send),
                        onClick = { onEvent(ForgotPasswordEvent.Submit) },
                        loading = state.loading,
                    )
                }
            }
        }
    }
}

@ThemePreviews
@Composable
private fun ForgotPasswordEmptyPreview() = TravelMateTheme {
    ForgotPasswordScreen(ForgotPasswordUiState(), {}, {})
}

@ThemePreviews
@Composable
private fun ForgotPasswordErrorPreview() = TravelMateTheme {
    ForgotPasswordScreen(ForgotPasswordUiState(email = "sample@", error = uiText(R.string.error_email_invalid)), {}, {})
}

@ThemePreviews
@Composable
private fun ForgotPasswordSentPreview() = TravelMateTheme {
    ForgotPasswordScreen(ForgotPasswordUiState(email = "sample@example.com", sent = true), {}, {})
}
