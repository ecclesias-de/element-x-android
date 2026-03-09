package io.element.android.features.login.impl.screens.emailselectaccountprovider

import com.google.common.truth.Truth.assertThat
import io.element.android.appconfig.AuthenticationConfig
import io.element.android.features.enterprise.test.FakeEnterpriseService
import io.element.android.features.login.impl.accountprovider.AccountProviderDataSource
import io.element.android.features.login.impl.resolver.FakeEmailResolver
import io.element.android.features.login.impl.screens.emailselectlaccountprovider.EmailSelectAccountProviderEvents
import io.element.android.features.login.impl.screens.emailselectlaccountprovider.EmailSelectAccountProviderPresenter
import io.element.android.features.login.impl.screens.onboarding.createLoginHelper
import io.element.android.features.login.impl.web.FakeWebClientUrlForAuthenticationRetriever
import io.element.android.features.login.impl.web.WebClientUrlForAuthenticationRetriever
import io.element.android.libraries.architecture.AsyncData
import io.element.android.libraries.matrix.api.auth.MatrixAuthenticationService
import io.element.android.libraries.matrix.api.auth.MatrixHomeServerDetails
import io.element.android.libraries.matrix.test.AN_EXCEPTION
import io.element.android.libraries.matrix.test.auth.FakeMatrixAuthenticationService
import io.element.android.libraries.oidc.api.OidcActionFlow
import io.element.android.libraries.oidc.test.customtab.FakeOidcActionFlow
import io.element.android.tests.testutils.WarmUpRule
import io.element.android.tests.testutils.test
import io.element.android.tests.testutils.testCoroutineDispatchers
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test

const val AN_EMAIL = "test@matrix.org"

class EmailSelectAccountProviderPresenterTest {
    @get:Rule
    val warmUpRule = WarmUpRule()

    @Test
    fun `present - initial state`() = runTest {
        createEmailSelectAccountProviderPresenter(FakeEmailResolver(testCoroutineDispatchers())).test {
            val initialState = awaitItem()
            assertThat(initialState.email).isEqualTo("")
            assertThat(/* actual = */ initialState.action).isEqualTo(AsyncData.Uninitialized)
            assertThat(initialState.loginMode).isEqualTo(AsyncData.Uninitialized)
        }
    }

    @Test
    fun `present - enter email`() = runTest {
        createEmailSelectAccountProviderPresenter(FakeEmailResolver(testCoroutineDispatchers())).test {
            val initialState = awaitItem()
            initialState.eventSink.invoke(EmailSelectAccountProviderEvents.SetEmail(AN_EMAIL))
            val state1 = awaitItem()
            assertThat(state1.email).isEqualTo(AN_EMAIL)
        }
    }

    @Test
    fun `present - submit`() = runTest {
        val accountProviderDataSource = AccountProviderDataSource(FakeEnterpriseService())

        val authenticationService = FakeMatrixAuthenticationService(
            setHomeserverResult = {
                Result.success(MatrixHomeServerDetails(it, supportsPasswordLogin = true, supportsOidcLogin = false))
            },
        )
        
        createEmailSelectAccountProviderPresenter(FakeEmailResolver(testCoroutineDispatchers()), accountProviderDataSource, authenticationService).test {
            val initialState = awaitItem()
            initialState.eventSink.invoke(EmailSelectAccountProviderEvents.SetEmail(AN_EMAIL))
            val state1 = awaitItem()
            state1.eventSink.invoke(EmailSelectAccountProviderEvents.Submit)
            skipItems(1)
            val state2 = awaitItem()
            assertThat(state2.action).isInstanceOf(AsyncData.Loading::class.java)
            assertThat(state2.loginMode).isInstanceOf(AsyncData.Loading::class.java)
            skipItems(1)
            val state3 = awaitItem()
            assertThat(state3.action).isEqualTo(AsyncData.Success(Unit))
            assertThat(state3.loginMode).isInstanceOf(AsyncData.Success::class.java)
            val accountProvider = accountProviderDataSource.flow.value
            assertThat(accountProvider.url).isEqualTo(AuthenticationConfig.MATRIX_ORG_URL)
            assertThat(accountProvider.defaultLogin).isEqualTo(AN_EMAIL)
        }
    }

    @Test
    fun `present - submit with error`() = runTest {
        createEmailSelectAccountProviderPresenter(FakeEmailResolver(testCoroutineDispatchers()) {
            throw AN_EXCEPTION
        }).test {
            val initialState = awaitItem()
            initialState.eventSink.invoke(EmailSelectAccountProviderEvents.SetEmail(AN_EMAIL))
            val state1 = awaitItem()
            state1.eventSink.invoke(EmailSelectAccountProviderEvents.Submit)
            val state2 = awaitItem()
            assertThat(state2.action).isInstanceOf(AsyncData.Loading::class.java)
            val state3 = awaitItem()
            assertThat(state3.action).isEqualTo(AsyncData.Failure<Unit>(AN_EXCEPTION))
        }
    }

    @Test
    fun `present - clear error`() = runTest {
        createEmailSelectAccountProviderPresenter(FakeEmailResolver(testCoroutineDispatchers()) {
            throw AN_EXCEPTION
        }).test {
            val initialState = awaitItem()
            initialState.eventSink.invoke(EmailSelectAccountProviderEvents.SetEmail(AN_EMAIL))
            val state1 = awaitItem()
            state1.eventSink.invoke(EmailSelectAccountProviderEvents.Submit)
            val state2 = awaitItem()
            assertThat(state2.action).isInstanceOf(AsyncData.Loading::class.java)
            val state3 = awaitItem()
            assertThat(state3.action).isEqualTo(AsyncData.Failure<Unit>(AN_EXCEPTION))
            state3.eventSink(EmailSelectAccountProviderEvents.ClearError)
            val state4 = awaitItem()
            assertThat(state4.action).isEqualTo(AsyncData.Uninitialized)
        }
    }
    
    private fun createEmailSelectAccountProviderPresenter(
        emailResolver: FakeEmailResolver,
        accountProviderDataSource: AccountProviderDataSource = AccountProviderDataSource(FakeEnterpriseService()),
        matrixAuthenticationService: MatrixAuthenticationService = FakeMatrixAuthenticationService(),
        defaultOidcActionFlow: OidcActionFlow = FakeOidcActionFlow(),
        webClientUrlForAuthenticationRetriever: WebClientUrlForAuthenticationRetriever = FakeWebClientUrlForAuthenticationRetriever(),
    ): EmailSelectAccountProviderPresenter {
        return EmailSelectAccountProviderPresenter(
            accountProviderDataSource = accountProviderDataSource,
            loginHelper = createLoginHelper(
                authenticationService = matrixAuthenticationService,
                oidcActionFlow = defaultOidcActionFlow,
                webClientUrlForAuthenticationRetriever = webClientUrlForAuthenticationRetriever,
            ),
            emailResolver = emailResolver
        )
    }
}
