package io.element.android.features.login.impl.screens.emailselectlaccountprovider

import androidx.compose.ui.tooling.preview.PreviewParameterProvider
import io.element.android.features.login.impl.login.LoginMode
import io.element.android.features.login.impl.screens.createaccount.AccountCreationNotSupported
import io.element.android.libraries.architecture.AsyncData

open class EmailSelectAccountProviderStateProvider : PreviewParameterProvider<EmailSelectAccountProviderState> {
    override val values: Sequence<EmailSelectAccountProviderState>
        get() = sequenceOf(
            aEmailSelectAccountProviderState(),
            aEmailSelectAccountProviderState(email = "user@example.com"),
            // Loading
            aEmailSelectAccountProviderState(action = AsyncData.Loading()),
            aEmailSelectAccountProviderState(loginMode = AsyncData.Loading()),
            // Error
            aEmailSelectAccountProviderState(action = AsyncData.Failure(Exception("An error occurred"))),
            aEmailSelectAccountProviderState(loginMode = AsyncData.Failure(AccountCreationNotSupported())),
        )
}

fun aEmailSelectAccountProviderState(
    loginMode: AsyncData<LoginMode> = AsyncData.Uninitialized,
    email: String = "",
    action: AsyncData<Unit> = AsyncData.Uninitialized,
    eventSink: (EmailSelectAccountProviderEvents) -> Unit = {},
) = EmailSelectAccountProviderState(
    loginMode = loginMode,
    email = email,
    action = action,
    eventSink = eventSink,
)
