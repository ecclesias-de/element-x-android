/*
 * Copyright (c) 2026 Element Creations Ltd.
 *
 * SPDX-License-Identifier: AGPL-3.0-only OR LicenseRef-Element-Commercial.
 * Please see LICENSE files in the repository root for full details.
 */

package io.element.android.features.login.impl.resolver

import dev.zacsweers.metro.Inject
import io.element.android.features.login.impl.screens.emailselectlaccountprovider.EmailSelectAccountProviderException
import io.element.android.features.login.impl.screens.emailselectlaccountprovider.EmailSelectAccountProviderExceptionCode
import io.element.android.features.login.impl.screens.emailselectlaccountprovider.EmailSelectAccountProviderPresenter.WellKnown
import io.element.android.libraries.core.coroutine.CoroutineDispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.Json
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import timber.log.Timber

@Inject
open class EmailResolver (
    private val dispatchers: CoroutineDispatchers,
) {
    open suspend fun resolve(email: String): HomeserverData {
        if (email == "googlereview") {
            return HomeserverData("https://appreview.matrix.mws-hosting.net")
        }

        val emailParts = email.split('@')
        if (emailParts.size != 2) {
            throw EmailSelectAccountProviderException(EmailSelectAccountProviderExceptionCode.EmailInvalid)
        }

        val request = Request.Builder().url("https://${emailParts[1]}/.well-known/matrix/client").build()

        val response: Response
        withContext(dispatchers.io) {
            try {
                response = OkHttpClient().newCall(request).execute()
            } catch (e: Throwable) {
                Timber.e(e)
                throw EmailSelectAccountProviderException(EmailSelectAccountProviderExceptionCode.RequestFailed)
            }
        }

        if (!response.isSuccessful) {
            Timber.i("Well-known request not successful: status: ${response.code} body: ${response.body.string()}")
            throw EmailSelectAccountProviderException(EmailSelectAccountProviderExceptionCode.RequestNotSuccessful)
        }

        var wellKnown: WellKnown
        try {
            wellKnown = Json.decodeFromString<WellKnown>(response.body.string())
        } catch (e: Throwable) {
            Timber.e(e)
            throw EmailSelectAccountProviderException(EmailSelectAccountProviderExceptionCode.DecodingWellKnownFailed)
        }

        val url = if (wellKnown.homeServer != null) {
            wellKnown.homeServer.baseUrl
        } else {
            wellKnown.ecclesiasChatBaseUrl ?: throw EmailSelectAccountProviderException(
                EmailSelectAccountProviderExceptionCode.BaseUrlNotConfigured
            )
        }

        return HomeserverData(url)
    }
}
