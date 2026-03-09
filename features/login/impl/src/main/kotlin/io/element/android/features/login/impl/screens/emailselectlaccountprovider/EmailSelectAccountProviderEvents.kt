package io.element.android.features.login.impl.screens.emailselectlaccountprovider

sealed interface EmailSelectAccountProviderEvents {
    data class SetEmail(val email: String) : EmailSelectAccountProviderEvents
    data object Submit : EmailSelectAccountProviderEvents
    data object ClearError : EmailSelectAccountProviderEvents
}
