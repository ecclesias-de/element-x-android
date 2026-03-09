@file:OptIn(ExperimentalMaterial3Api::class)

package io.element.android.features.login.impl.screens.emailselectlaccountprovider

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.platform.LocalAutofillManager
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentType
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.PreviewParameter
import androidx.compose.ui.unit.dp
import io.element.android.appconfig.ApplicationConfig
import io.element.android.compound.theme.ElementTheme
import io.element.android.compound.tokens.generated.CompoundIcons
import io.element.android.features.login.impl.R
import io.element.android.features.login.impl.login.LoginModeView
import io.element.android.libraries.architecture.AsyncData
import io.element.android.libraries.designsystem.atomic.molecules.ButtonColumnMolecule
import io.element.android.libraries.designsystem.atomic.molecules.IconTitleSubtitleMolecule
import io.element.android.libraries.designsystem.components.BigIcon
import io.element.android.libraries.designsystem.components.dialogs.ErrorDialog
import io.element.android.libraries.designsystem.components.form.textFieldState
import io.element.android.libraries.designsystem.modifiers.onTabOrEnterKeyFocusNext
import io.element.android.libraries.designsystem.preview.ElementPreview
import io.element.android.libraries.designsystem.preview.PreviewsDayNight
import io.element.android.libraries.designsystem.theme.components.Button
import io.element.android.libraries.designsystem.theme.components.Icon
import io.element.android.libraries.designsystem.theme.components.Scaffold
import io.element.android.libraries.designsystem.theme.components.TextField
import io.element.android.libraries.designsystem.theme.components.TopAppBar
import io.element.android.libraries.matrix.api.auth.OidcDetails
import io.element.android.libraries.testtags.TestTags
import io.element.android.libraries.testtags.testTag
import io.element.android.libraries.ui.strings.CommonStrings

@Composable
fun EmailSelectAccountProviderView(
    state: EmailSelectAccountProviderState,
    onLearnMoreClick: () -> Unit,
    onOidcDetails: (OidcDetails) -> Unit,
    onNeedLoginPassword: () -> Unit,
    onCreateAccountContinue: (url: String) -> Unit,
    modifier: Modifier = Modifier,
) {
    val autofillManager = LocalAutofillManager.current

    val isLoading by remember(state.action) {
        derivedStateOf {
            state.action is AsyncData.Loading
        }
    }

    val isLoginModeLoading by remember(state.loginMode) {
        derivedStateOf {
            state.loginMode is AsyncData.Loading
        }
    }

    val focusManager = LocalFocusManager.current

    fun submit() {
        // Clear focus to prevent keyboard issues with textfields
        focusManager.clearFocus(force = true)

        autofillManager?.commit()

        state.eventSink(EmailSelectAccountProviderEvents.Submit)
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {},
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
                .padding(padding)
                .consumeWindowInsets(padding)
                .verticalScroll(state = rememberScrollState())
                .padding(start = 20.dp, end = 20.dp, bottom = 20.dp),
        ) {
            IconTitleSubtitleMolecule(
                modifier = Modifier.padding(top = 16.dp, bottom = 32.dp, start = 16.dp, end = 16.dp),
                iconStyle = BigIcon.Style.Default(CompoundIcons.HomeSolid()),
                title = stringResource(
                    id = R.string.screen_onboarding_sign_in_to,
                    ApplicationConfig.APPLICATION_NAME
                ),
                subTitle = stringResource(id = R.string.screen_login_subtitle)
            )
            Spacer(Modifier.height(40.dp))
            LoginForm(
                state = state,
                isLoading = isLoading || isLoginModeLoading,
                onSubmit = ::submit
            )
            // Min spacing
            Spacer(Modifier.height(24.dp))
            // Flexible spacing to keep the submit button at the bottom
            Spacer(modifier = Modifier.weight(1f))
            // Submit
            Box(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
            ) {
                ButtonColumnMolecule {
                    Button(
                        text = stringResource(CommonStrings.action_continue),
                        showProgress = isLoading || isLoginModeLoading,
                        onClick = ::submit,
                        enabled = !isLoading &&
                            !isLoginModeLoading &&
                            !state.action.isFailure() &&
                            !state.loginMode.isFailure() &&
                            state.email != "",
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag(TestTags.loginContinue)
                    )
                    Spacer(modifier = Modifier.height(48.dp))
                }
            }
        }

        if (state.action is AsyncData.Failure) {
            LoginErrorDialog(error = state.action.error, onDismiss = {
                state.eventSink(EmailSelectAccountProviderEvents.ClearError)
            })
        }

        LoginModeView(
            loginMode = state.loginMode,
            onClearError = {
                state.eventSink(EmailSelectAccountProviderEvents.ClearError)
            },
            onLearnMoreClick = onLearnMoreClick,
            onOidcDetails = onOidcDetails,
            onNeedLoginPassword = onNeedLoginPassword,
            onCreateAccountContinue = onCreateAccountContinue,
        )
    }
}

@Composable
private fun LoginForm(
    state: EmailSelectAccountProviderState,
    isLoading: Boolean,
    onSubmit: () -> Unit,
) {
    var emailFieldState by textFieldState(stateValue = state.email)

    val focusManager = LocalFocusManager.current
    val eventSink = state.eventSink

    Column {
        TextField(
            label = stringResource(R.string.screen_login_form_header),
            value = emailFieldState,
            enabled = !isLoading,
            modifier = Modifier
                .fillMaxWidth()
                .onTabOrEnterKeyFocusNext(focusManager)
                .testTag(TestTags.loginEmailUsername)
                .semantics {
                    contentType = ContentType.EmailAddress
                },
            placeholder = stringResource(R.string.common_email),
            onValueChange = {
                val sanitized = it.sanitize()
                emailFieldState = sanitized
                eventSink(EmailSelectAccountProviderEvents.SetEmail(sanitized))
            },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next
            ),
            keyboardActions = KeyboardActions(
                onDone = { onSubmit() }
            ),
            singleLine = true,
            trailingIcon = if (emailFieldState.isNotEmpty()) {
                {
                    Box(Modifier.clickable {
                        emailFieldState = ""
                        eventSink(EmailSelectAccountProviderEvents.SetEmail(""))
                    }) {
                        Icon(
                            imageVector = CompoundIcons.Close(),
                            contentDescription = stringResource(CommonStrings.action_clear),
                            tint = ElementTheme.colors.iconSecondary
                        )
                    }
                }
            } else {
                null
            },
        )
    }
}

private fun String.sanitize(): String {
    return replace("\n", "")
}

@Composable
private fun LoginErrorDialog(error: Throwable, onDismiss: () -> Unit) {
    ErrorDialog(
        title = stringResource(id = CommonStrings.dialog_title_error),
        content = stringResource(translateException(error)),
        onSubmit = onDismiss
    )
}

private fun translateException(throwable: Throwable): Int {
    val exception = throwable as? EmailSelectAccountProviderException ?: return R.string.screen_email_select_account_provider_exception_unknown
    return when (exception.code) {
        EmailSelectAccountProviderExceptionCode.EmailInvalid -> R.string.screen_email_select_account_provider_exception_email_invalid
        EmailSelectAccountProviderExceptionCode.RequestFailed -> R.string.screen_email_select_account_provider_exception_request_failed
        EmailSelectAccountProviderExceptionCode.RequestNotSuccessful -> R.string.screen_email_select_account_provider_exception_request_not_successful
        EmailSelectAccountProviderExceptionCode.DecodingWellKnownFailed -> R.string.screen_email_select_account_provider_exception_decoding_well_known_failed
        EmailSelectAccountProviderExceptionCode.BaseUrlNotConfigured -> R.string.screen_email_select_account_provider_exception_base_url_not_configured
    }
}

@PreviewsDayNight
@Composable
internal fun EmailSelectAccountProviderViewPreview(@PreviewParameter(EmailSelectAccountProviderStateProvider::class) state: EmailSelectAccountProviderState) = ElementPreview {
    EmailSelectAccountProviderView(
        state = state,
        onLearnMoreClick = { },
        onOidcDetails = { },
        onNeedLoginPassword = { },
        onCreateAccountContinue = { }
    )
}
