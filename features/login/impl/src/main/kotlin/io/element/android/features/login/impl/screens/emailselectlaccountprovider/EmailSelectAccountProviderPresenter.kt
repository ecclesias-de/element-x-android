package io.element.android.features.login.impl.screens.emailselectlaccountprovider

import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import dev.zacsweers.metro.Inject
import io.element.android.features.login.impl.accountprovider.AccountProvider
import io.element.android.features.login.impl.accountprovider.AccountProviderDataSource
import io.element.android.features.login.impl.login.LoginHelper
import io.element.android.features.login.impl.resolver.EmailResolver
import io.element.android.libraries.architecture.AsyncData
import io.element.android.libraries.architecture.Presenter
import io.element.android.libraries.architecture.runCatchingUpdatingState
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.JsonIgnoreUnknownKeys

@Inject
class EmailSelectAccountProviderPresenter(
    private val accountProviderDataSource: AccountProviderDataSource,
    private val loginHelper: LoginHelper,
    private val emailResolver: EmailResolver,
) : Presenter<EmailSelectAccountProviderState> {
    @Composable
    override fun present(): EmailSelectAccountProviderState {
        val localCoroutineScope = rememberCoroutineScope()

        val loginMode by loginHelper.collectLoginMode()

        val action: MutableState<AsyncData<Unit>> = remember {
            mutableStateOf(AsyncData.Uninitialized)
        }

        val formState = rememberSaveable {
            mutableStateOf("")
        }

        fun handleEvent(event: EmailSelectAccountProviderEvents) {
            when (event) {
                is EmailSelectAccountProviderEvents.SetEmail -> formState.value = event.email
                EmailSelectAccountProviderEvents.Submit -> {
                    localCoroutineScope.submit(formState.value, action)
                }
                EmailSelectAccountProviderEvents.ClearError -> {
                    loginHelper.clearError()
                    action.value = AsyncData.Uninitialized
                }
            }
        }

        return EmailSelectAccountProviderState(
            loginMode = loginMode,
            email = formState.value,
            action = action.value,
            eventSink = ::handleEvent,
        )
    }

    @Serializable
    @OptIn(ExperimentalSerializationApi::class)
    @JsonIgnoreUnknownKeys
    data class MHomerServer(
        @SerialName("base_url")
        val baseUrl: String
    )

    @Serializable
    @OptIn(ExperimentalSerializationApi::class)
    @JsonIgnoreUnknownKeys
    data class WellKnown(
        @SerialName("m.homeserver")
        val homeServer: MHomerServer? = null,

        @SerialName("ecclesiasChat.baseUrl")
        val ecclesiasChatBaseUrl: String? = null,
    )

    private fun CoroutineScope.submit(email: String, action: MutableState<AsyncData<Unit>>) = launch {
        suspend {
            val homeserverData = emailResolver.resolve(email)

            accountProviderDataSource.setAccountProvider(AccountProvider(homeserverData.homeserverUrl, defaultLogin = email))

            loginHelper.submit(
                isAccountCreation = false,
                homeserverUrl = homeserverData.homeserverUrl,
                loginHint = null,
            )
        }.runCatchingUpdatingState(
            state = action,
        )
    }
}
