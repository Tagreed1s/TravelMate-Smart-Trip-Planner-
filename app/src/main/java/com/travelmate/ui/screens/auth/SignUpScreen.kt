package com.travelmate.ui.screens.auth

import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Email
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.travelmate.R
import com.travelmate.core.asString
import com.travelmate.core.uiText
import com.travelmate.ui.components.TMPrimaryButton
import com.travelmate.ui.components.TMTextField
import com.travelmate.ui.theme.Spacing
import com.travelmate.ui.theme.ThemePreviews
import com.travelmate.ui.theme.TravelMateTheme

/** Route: sign_up. Full name, email, password and confirmation; opens Explore when the account exists. */
@Composable
fun SignUpRoute(
    onSignedUp: () -> Unit,
    onLogIn: () -> Unit,
    viewModel: SignUpViewModel = viewModel(factory = SignUpViewModel.Factory),
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val currentOnSignedUp by rememberUpdatedState(onSignedUp)

    LaunchedEffect(viewModel) {
        viewModel.effects.collect { effect ->
            when (effect) {
                SignUpEffect.SignedUp -> currentOnSignedUp()
            }
        }
    }
    val message = state.message?.asString()
    LaunchedEffect(message) {
        message?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.onEvent(SignUpEvent.MessageShown)
        }
    }

    SignUpScreen(state = state, onEvent = viewModel::onEvent, snackbarHostState = snackbarHostState, onLogIn = onLogIn)
}

@Composable
fun SignUpScreen(
    state: SignUpUiState,
    onEvent: (SignUpEvent) -> Unit,
    snackbarHostState: SnackbarHostState,
    onLogIn: () -> Unit,
) {
    val enabled = !state.loading
    AuthScaffold(snackbarHostState) {
        AuthHeading(title = stringResource(R.string.signup_title), subtitle = stringResource(R.string.signup_subtitle))
        TMTextField(
            value = state.name,
            onValueChange = { onEvent(SignUpEvent.NameChanged(it)) },
            label = stringResource(R.string.label_full_name),
            leadingIcon = Icons.Rounded.Person,
            error = state.errors[SignUpField.NAME]?.asString(),
            enabled = enabled,
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Next),
        )
        TMTextField(
            value = state.email,
            onValueChange = { onEvent(SignUpEvent.EmailChanged(it)) },
            label = stringResource(R.string.label_email),
            leadingIcon = Icons.Rounded.Email,
            error = state.errors[SignUpField.EMAIL]?.asString(),
            enabled = enabled,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email, imeAction = ImeAction.Next),
        )
        TMTextField(
            value = state.password,
            onValueChange = { onEvent(SignUpEvent.PasswordChanged(it)) },
            label = stringResource(R.string.label_password),
            leadingIcon = Icons.Rounded.Lock,
            isPassword = true,
            error = state.errors[SignUpField.PASSWORD]?.asString(),
            enabled = enabled,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Next),
        )
        TMTextField(
            value = state.confirm,
            onValueChange = { onEvent(SignUpEvent.ConfirmChanged(it)) },
            label = stringResource(R.string.label_confirm_password),
            leadingIcon = Icons.Rounded.Lock,
            isPassword = true,
            error = state.errors[SignUpField.CONFIRM]?.asString(),
            enabled = enabled,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { onEvent(SignUpEvent.Submit) }),
        )
        Spacer(Modifier.height(Spacing.sm))
        TMPrimaryButton(text = stringResource(R.string.signup_button), onClick = { onEvent(SignUpEvent.Submit) }, loading = state.loading)
        AuthSwitchLink(
            question = stringResource(R.string.signup_have_account),
            action = stringResource(R.string.login_button),
            onClick = onLogIn, enabled = enabled)
    }
}

@ThemePreviews
@Composable
private fun SignUpEmptyPreview() = TravelMateTheme {
    SignUpScreen(SignUpUiState(), {}, remember { SnackbarHostState() }, {})
}

@ThemePreviews
@Composable
private fun SignUpErrorPreview() = TravelMateTheme {
    SignUpScreen(
        state = SignUpUiState(
            email = "sample@example.com",
            password = "abc",
            confirm = "abd",
            submitted = true,
            errors = mapOf(
                SignUpField.NAME to uiText(R.string.error_name_empty),
                SignUpField.PASSWORD to uiText(R.string.error_password_short, 6),
                SignUpField.CONFIRM to uiText(R.string.error_password_mismatch),
            ),
        ),
        onEvent = {},
        snackbarHostState = remember { SnackbarHostState() },
        onLogIn = {},
    )
}

@ThemePreviews
@Composable
private fun SignUpLoadingPreview() = TravelMateTheme {
    SignUpScreen(
        state = SignUpUiState(name = "SAMPLE User", email = "sample@example.com", password = "secret1", confirm = "secret1", loading = true),
        onEvent = {},
        snackbarHostState = remember { SnackbarHostState() },
        onLogIn = {},
    )
}
