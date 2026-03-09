package io.element.android.features.login.impl.screens.emailselectlaccountprovider

enum class EmailSelectAccountProviderExceptionCode {
    EmailInvalid,
    RequestFailed,
    RequestNotSuccessful,
    DecodingWellKnownFailed,
    BaseUrlNotConfigured,
}
class EmailSelectAccountProviderException(val code: EmailSelectAccountProviderExceptionCode, message: String = "") : Exception(message) {
}
