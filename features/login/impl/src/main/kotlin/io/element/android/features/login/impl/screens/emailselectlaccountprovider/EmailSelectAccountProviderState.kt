package io.element.android.features.login.impl.screens.emailselectlaccountprovider

import io.element.android.features.login.impl.login.LoginMode
import io.element.android.libraries.architecture.AsyncData

data class EmailSelectAccountProviderState(
    val loginMode: AsyncData<LoginMode>,
    val email: String,
    val action: AsyncData<Unit>,
    val eventSink: (EmailSelectAccountProviderEvents) -> Unit
)


